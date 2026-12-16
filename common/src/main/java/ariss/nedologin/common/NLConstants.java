package ariss.nedologin.common;

import net.minecraft.resources.ResourceLocation;

import java.nio.file.Path;
import java.nio.file.Paths;

public final class NLConstants {
    public static final String MODID = "nedologin";
    public static final Path NL_ENTRY = Paths.get(".","nl_entries.dat");
    public static final int MAX_PASSWORD_LENGTH = 100;
    public static final int BCRYPT_COST = 10;
    public static final int MARIADB_TIMEOUT = 10;

    // ResourceLocation's constructors went private in 1.21; route all construction through here.
    public static ResourceLocation id(String namespace, String path) {
        #if MC_VER >= MC_1_21_1
        return ResourceLocation.fromNamespaceAndPath(namespace, path);
        #else
        return new ResourceLocation(namespace, path);
        #endif
    }

    public static ResourceLocation id(String location) {
        #if MC_VER >= MC_1_21_1
        return ResourceLocation.parse(location);
        #else
        return new ResourceLocation(location);
        #endif
    }
}
