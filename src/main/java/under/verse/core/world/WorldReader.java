package under.verse.core.world;

import java.io.*;
import under.verse.core.packet.VarIntReader;
import java.util.HashMap;
import under.verse.core.Material;
import under.verse.core.block.Block;

public class WorldReader {
    
    public static void readChunk(String world, Chunk chunk) throws IOException {
        File worldsFolder = new File("worlds");
        if (!worldsFolder.exists() || !worldsFolder.isDirectory()) worldsFolder.mkdir();
        File worldFolder = new File("worlds/" + world);
        if (!worldFolder.exists() || !worldFolder.isDirectory()) worldFolder.mkdir();
        File rg = new File("worlds/" + world + "/regions/rg-" + chunk.getX() + "-" + chunk.getZ() + ".rg");
        if (!rg.exists()) return;
        try (FileInputStream file = new FileInputStream(rg)) {
            String[] lines = new String(file.readAllBytes()).split("\n");
            for (String temp : lines) {
                 String[] line = temp.split(":");
                 String[] loc = line[0].split("/");
                 Block b = chunk.getBlocks()[Integer.parseInt(loc[0])][Integer.parseInt(loc[1])][Integer.parseInt(loc[2])];
                 if (b == null) chunk.getBlocks()[Integer.parseInt(loc[0])][Integer.parseInt(loc[1])][Integer.parseInt(loc[2])] = Block.of(Material.valueOf(line[1].trim()));
                 else b.setType(Material.valueOf(line[1].trim()));
            }
        }
    }
}
