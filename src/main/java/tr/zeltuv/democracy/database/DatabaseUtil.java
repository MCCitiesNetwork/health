package tr.zeltuv.democracy.database;

import javax.annotation.Nonnull;
import java.nio.ByteBuffer;
import java.util.UUID;

public class DatabaseUtil {

    private DatabaseUtil() {

    }

    @Nonnull
    public static byte[] getBytes(@Nonnull UUID uuid) {
        long lsb = uuid.getLeastSignificantBits();
        long msb = uuid.getMostSignificantBits();
        ByteBuffer byteBuffer = ByteBuffer.allocate(16);
        byteBuffer.putLong(msb);
        byteBuffer.putLong(lsb);
        return byteBuffer.array();
    }

    @Nonnull
    public static UUID getUUID(@Nonnull byte[] bytes) {
        ByteBuffer byteBuffer = ByteBuffer.wrap(bytes);
        long msb = byteBuffer.getLong();
        long lsb = byteBuffer.getLong();
        return new UUID(msb, lsb);
    }


}
