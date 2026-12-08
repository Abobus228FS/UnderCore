package under.verse.core.network;

import java.io.*;
import java.net.*;
import under.verse.core.NamespaceKey;
import under.verse.core.world.Chunk;
import under.verse.core.entity.Player;
import under.verse.core.network.packet.play.*;
import under.verse.core.network.packet.login.*;
import under.verse.core.network.packet.handshake.*;
import under.verse.core.network.packet.status.*;
import under.verse.core.network.packet.*;
import under.verse.core.UnderCore;
import under.verse.core.Logger;
import java.util.concurrent.*;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.List;
import java.util.ArrayList;
import java.nio.charset.StandardCharsets;
import under.verse.core.event.EventManager;
import under.verse.core.event.player.PlayerQuitEvent;
import under.verse.core.event.player.PlayerChatEvent;
import under.verse.core.event.player.PlayerJoinEvent;
import under.verse.core.event.player.PlayerCommandEvent;

public final class NetworkManager {

    private final DataOutStream out;
    private final DataInStream in;
    private final Socket socket;
    private static ServerSocket serverSocket;
    private final Player player;
    private volatile boolean writing;
    private NetworkStage stage = NetworkStage.HANDSHAKE;
    private final List<Chunk> chunks = new ArrayList<>();
    private final java.util.concurrent.BlockingQueue<ClientboundPacket> packetList = new java.util.concurrent.LinkedBlockingQueue<>();
    private static final CopyOnWriteArraySet<Player> playerList;
    private static final HashMap<NetworkStage, HashMap<Integer, ClientboundPacket>> clientboundPackets = new HashMap<>();
    private static final HashMap<NetworkStage, HashMap<Integer, ServerboundPacket>> serverboundPackets = new HashMap<>();
    static {
        clientboundPackets.put(NetworkStage.STATUS, new HashMap<>());
        clientboundPackets.put(NetworkStage.HANDSHAKE, new HashMap<>());
        clientboundPackets.put(NetworkStage.LOGIN, new HashMap<>());
        clientboundPackets.put(NetworkStage.PLAY, new HashMap<>());
        serverboundPackets.put(NetworkStage.STATUS, new HashMap<>());
        serverboundPackets.put(NetworkStage.HANDSHAKE, new HashMap<>());
        serverboundPackets.put(NetworkStage.LOGIN, new HashMap<>());
        serverboundPackets.put(NetworkStage.PLAY, new HashMap<>());
        serverboundPackets.get(NetworkStage.STATUS).put(0, new ServerboundServerListStatusRequestPacket());
        clientboundPackets.get(NetworkStage.STATUS).put(0, new ClientboundServerListStatusResponsePacket());
        serverboundPackets.get(NetworkStage.STATUS).put(1, new ServerboundServerListPingRequestPacket());
        clientboundPackets.get(NetworkStage.STATUS).put(1, new ClientboundServerListPingResponsePacket());
        serverboundPackets.get(NetworkStage.HANDSHAKE).put(0, new ServerboundHandshakePacket());
        serverboundPackets.get(NetworkStage.LOGIN).put(0, new ServerboundLoginStartPacket());
        clientboundPackets.get(NetworkStage.LOGIN).put(2, new ClientboundLoginSuccessPacket());
        clientboundPackets.get(NetworkStage.PLAY).put(0x25, new ClientboundJoinGamePacket());
        serverboundPackets.get(NetworkStage.PLAY).put(0x0F, new ServerboundKeepAlivePacket());
        clientboundPackets.get(NetworkStage.PLAY).put(0x20, new ClientboundKeepAlivePacket());
        clientboundPackets.get(NetworkStage.PLAY).put(0x31, new ClientboundPlayerAbilitiesPacket());
        serverboundPackets.get(NetworkStage.PLAY).put(0x0B, new ServerboundPluginMessagePacket());
        serverboundPackets.get(NetworkStage.PLAY).put(0x1A, new ServerboundPlayerDiggingPacket());
        serverboundPackets.get(NetworkStage.PLAY).put(0x12, new ServerboundMovePlayerPosRotPacket());
        serverboundPackets.get(NetworkStage.PLAY).put(0x11, new ServerboundMovePlayerPosPacket());
        serverboundPackets.get(NetworkStage.PLAY).put(0x13, new ServerboundMovePlayerRotPacket());
        serverboundPackets.get(NetworkStage.PLAY).put(0x2C, new ServerboundPlayerBlockPlacementPacket());
        serverboundPackets.get(NetworkStage.PLAY).put(0x03, new ServerboundChatPacket());
        try {
            int serverPort = UnderCore.getServerProperties().getInt("server-port", 30006);
            serverSocket = new ServerSocket(serverPort);
            Logger.getLogger().info("Сервер стартовал на 0.0.0.0:" + serverPort);
            Field playersField = UnderCore.class.getDeclaredField("players");
            playersField.setAccessible(true);
            playerList = (CopyOnWriteArraySet<Player>) playersField.get(null);
        } catch (Exception e) {
            Logger.getLogger().fatal(e);
            UnderCore.shutdown();
            throw new ExceptionInInitializerError(e);
        }
        Thread.startVirtualThread(() -> {
            try {
                while (true) {
                    Socket sockett = serverSocket.accept();
                    Player player = new Player(sockett);
                    playerList.add(player);
                }
            } catch (IOException e) { e.printStackTrace(); }
        });
    }
    
    public NetworkManager(Player player, Socket socket) {
        this.player = player;
        this.socket = socket;
        try {
            out = new DataOutStream(socket.getOutputStream(), this);
            in = new DataInStream(socket.getInputStream(), this);
            socket.setSoTimeout(50);
        } catch (IOException e) {
            throw new ExceptionInInitializerError(e);
        }
        start();
    }
    private void start() {
        Thread.startVirtualThread(() -> {
            try {
                UnderCore.getScheduler().runTaskTimer((task) -> {
                    if (!this.socket.isClosed()) {
                        send(clientboundPackets.get(NetworkStage.PLAY).get(0x20));
                    } else task.cancel();
                }, 100L, 200L);
                Packet nextPacket = null;
                while (true) {
                    ClientboundPacket sendPacket = packetList.poll();
                    if (sendPacket != null) {
                        out.write(sendPacket.getId());
                        sendPacket.write(out, this);
                        out.flush();
                        continue;
                    }
                    if (nextPacket != null) {
                        if (nextPacket instanceof ClientboundPacket packet) {
                            out.write(packet.getId());
                            System.out.println(packet.getClass().getSimpleName());
                            NextPacket np = packet.write(out, this);
                            System.out.println(packet.getClass().getSimpleName() + " wawa");
                            out.flush();
                            if (np == null) {
                                nextPacket = null;
                                continue;
                            }
                            if (np.side() == PacketSide.CLIENT) nextPacket = clientboundPackets.get(stage).get(np.id());
                            else nextPacket = serverboundPackets.get(stage).get(np.id());
                        }
                        if (nextPacket instanceof ServerboundPacket packet) {
                            NextPacket np = packet.read(in, this);
                            if (np == null) {
                                nextPacket = null;
                                continue;
                            }
                            if (np.side() == PacketSide.CLIENT) nextPacket = clientboundPackets.get(stage).get(np.id());
                            else nextPacket = serverboundPackets.get(stage).get(np.id());
                        }
                        continue;
                    }
                    int packetLength = 0;
                    try {
                        packetLength = in.readVarint();
                    } catch (java.net.SocketTimeoutException ignored) { continue; }
                    if (packetLength == -1) {
                  //      System.out.println("555");
                        break;
                    }
                    if (packetLength == 0) continue;
                    player.setData(NamespaceKey.create("undercore", "packet_length"), packetLength);
                    int packetId = in.readVarint();
                    ServerboundPacket sPacket = serverboundPackets.get(stage).get(packetId);
                    if (sPacket == null) {
                        in.skip(packetLength - 1);
                        continue;
                    }
                    NextPacket nextPackettt = sPacket.read(in, this);
                    if (nextPackettt == null) continue;
                    if (nextPackettt.side() == PacketSide.SERVER) {
                        ServerboundPacket nextPackett = serverboundPackets.get(stage).get(nextPackettt.id());
                        if (nextPackett == null) continue;
                        nextPacket = nextPackett;
                    }
             //       ServerboundPacket packet;
               }
                        socket.close();
                    //    System.out.println("111");
                    } catch (IOException e) {
                        e.printStackTrace();
                    } finally {
                        try {
                            socket.close();
                      //  System.out.println("222");
                        } catch (IOException ex) {
                            ex.printStackTrace();
                        }
                        playerList.remove(player);
                        //System.out.println("333");
                        if (stage != NetworkStage.STATUS) EventManager.throwEvent(new PlayerQuitEvent(player));
                    }
        });
    }
    public Player getPlayer() {
        return player;
    }
    public void setStage(NetworkStage stage) {
        this.stage = stage;
    }
    public void send(ClientboundPacket packet) {
        if (packet == null) throw new IllegalArgumentException("Нельзя отправить null");
        packetList.add(packet);
    }
    public DataOutStream getOut() {
        return out;
    }
    public DataInStream getIn() {
        return in;
    }
    public Socket getSocket() {
        return socket;
    }
    public void addChunk() {
    }
    public static String getVersion(int protocol) {
    return switch (protocol) {
        // 1.7.x
        case 4 -> "1.7.2 - 1.7.5";
        case 5 -> "1.7.6 - 1.7.10";

        // 1.8.x
        case 47 -> "1.8 - 1.8.9";

        // 1.9.x
        case 107 -> "1.9";
        case 108 -> "1.9.1";
        case 109 -> "1.9.2";
        case 110 -> "1.9.3 - 1.9.4";

        // 1.10.x
        case 210 -> "1.10 - 1.10.2";

        // 1.11.x
        case 315 -> "1.11";
        case 316 -> "1.11.1 - 1.11.2";

        // 1.12.x
        case 335 -> "1.12";
        case 338 -> "1.12.1";
        case 340 -> "1.12.2";

        // 1.13.x
        case 393 -> "1.13";
        case 401 -> "1.13.1";
        case 404 -> "1.13.2";

        // 1.14.x
        case 477 -> "1.14";
        case 480 -> "1.14.1";
        case 485 -> "1.14.2";
        case 490 -> "1.14.3";
        case 498 -> "1.14.4";

        // 1.15.x
        case 573 -> "1.15";
        case 575 -> "1.15.1";
        case 578 -> "1.15.2";

        // 1.16.x
        case 735 -> "1.16";
        case 736 -> "1.16.1";
        case 751 -> "1.16.2";
        case 753 -> "1.16.3";
        case 754 -> "1.16.4 - 1.16.5";

        // 1.17.x
        case 755 -> "1.17";
        case 756 -> "1.17.1";

        // 1.18.x
        case 757 -> "1.18 - 1.18.1";
        case 758 -> "1.18.2";

        // 1.19.x
        case 759 -> "1.19";
        case 760 -> "1.19.1 - 1.19.2";
        case 761 -> "1.19.3";
        case 762 -> "1.19.4";

        // 1.20.x
        case 763 -> "1.20 - 1.20.1";
        case 764 -> "1.20.2";
        case 765 -> "1.20.3 - 1.20.4";
        case 766 -> "1.20.5 - 1.20.6";

        // 1.21.x
        case 767 -> "1.21 - 1.21.1";
        case 768 -> "1.21.2 - 1.21.3";
        case 769 -> "1.21.4";
        case 770 -> "1.21.5";
        case 771 -> "1.21.6";
        case 772 -> "1.21.7 - 1.21.8";
        case 773 -> "1.21.9 - 1.21.10";
        case 774 -> "1.21.11";

        // 26.x
        case 775 -> "26.1 - 26.1.2";
        case 776 -> "26.2";
        case 777 -> "26.3";

        default -> (protocol & 0x40000000) != 0 
                ? "Snapshot (" + protocol + ")" 
                : "Unknown (" + protocol + ")";
    };
    }
}
