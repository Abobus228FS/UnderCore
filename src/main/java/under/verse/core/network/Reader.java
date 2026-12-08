package under.verse.core.network;

import java.io.IOException;

@FunctionalInterface
public interface Reader {
    public Object read(DataInStream var1) throws IOException;
}
