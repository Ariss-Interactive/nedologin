package ariss.nedologin.common.network;

import ariss.nedologin.common.NLConstants;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

public final class NLPacketRegistry {
    public static final String PROTOCOL_VERSION = "1.2";

    public static final Packet<NLPackets.LoginPayload> MESSAGE_LOGIN = new Packet<>(
            id("message_login"),
            Direction.PLAY_TO_SERVER,
            NLPackets.LoginPayload.class,
            NLPackets::writeLogin,
            NLPackets::readLogin,
            NLPackets::handleLogin,
            null
    );

    public static final Packet<NLPackets.RequestLoginPayload> MESSAGE_REQUEST_LOGIN = new Packet<>(
            id("message_request_login"),
            Direction.PLAY_TO_CLIENT,
            NLPackets.RequestLoginPayload.class,
            NLPackets::writeRequestLogin,
            NLPackets::readRequestLogin,
            null,
            NLPackets::handleRequestLogin
    );

    public static final Packet<NLPackets.ChangePasswordPayload> MESSAGE_CHANGE_PASSWORD = new Packet<>(
            id("message_change_password"),
            Direction.PLAY_TO_SERVER,
            NLPackets.ChangePasswordPayload.class,
            NLPackets::writeChangePassword,
            NLPackets::readChangePassword,
            NLPackets::handleChangePassword,
            null
    );

    public static final Packet<NLPackets.ChangePasswordResponsePayload> MESSAGE_CHANGE_PASSWORD_RESPONSE = new Packet<>(
            id("message_change_password_response"),
            Direction.PLAY_TO_CLIENT,
            NLPackets.ChangePasswordResponsePayload.class,
            NLPackets::writeChangePasswordResponse,
            NLPackets::readChangePasswordResponse,
            null,
            NLPackets::handleChangePasswordResponse
    );

    private static final Packet<?>[] PACKETS = new Packet<?>[] {
            MESSAGE_LOGIN,
            MESSAGE_REQUEST_LOGIN,
            MESSAGE_CHANGE_PASSWORD,
            MESSAGE_CHANGE_PASSWORD_RESPONSE
    };

    private NLPacketRegistry() {}

    public static void registerAll(Registrar registrar) {
        for (Packet<?> packet : PACKETS) {
            register(registrar, packet);
        }
    }

    public static void registerServerbound(Registrar registrar) {
        for (Packet<?> packet : PACKETS) {
            if (packet.direction() == Direction.PLAY_TO_SERVER) {
                register(registrar, packet);
            }
        }
    }

    public static void registerClientbound(Registrar registrar) {
        for (Packet<?> packet : PACKETS) {
            if (packet.direction() == Direction.PLAY_TO_CLIENT) {
                register(registrar, packet);
            }
        }
    }

    private static <T> void register(Registrar registrar, Packet<T> packet) {
        registrar.register(packet);
    }

    private static ResourceLocation id(String path) {
        return new ResourceLocation(NLConstants.MODID, path);
    }

    public enum Direction {
        PLAY_TO_SERVER,
        PLAY_TO_CLIENT
    }

    @FunctionalInterface
    public interface Registrar {
        <T> void register(Packet<T> packet);
    }

    @FunctionalInterface
    public interface Encoder<T> {
        void encode(FriendlyByteBuf buffer, T payload);
    }

    @FunctionalInterface
    public interface Decoder<T> {
        T decode(FriendlyByteBuf buffer);
    }

    @FunctionalInterface
    public interface ServerHandler<T> {
        void handle(ServerPlayer player, T payload);
    }

    @FunctionalInterface
    public interface ClientHandler<T> {
        void handle(T payload);
    }

    public static final class Packet<T> {
        private final ResourceLocation id;
        private final Direction direction;
        private final Class<T> payloadType;
        private final Encoder<T> encoder;
        private final Decoder<T> decoder;
        private final ServerHandler<T> serverHandler;
        private final ClientHandler<T> clientHandler;

        private Packet(ResourceLocation id, Direction direction, Class<T> payloadType,
                       Encoder<T> encoder, Decoder<T> decoder, ServerHandler<T> serverHandler,
                       ClientHandler<T> clientHandler) {
            this.id = id;
            this.direction = direction;
            this.payloadType = payloadType;
            this.encoder = encoder;
            this.decoder = decoder;
            this.serverHandler = serverHandler;
            this.clientHandler = clientHandler;
        }

        public ResourceLocation id() {
            return id;
        }

        public Direction direction() {
            return direction;
        }

        public Class<T> payloadType() {
            return payloadType;
        }

        public void encode(FriendlyByteBuf buffer, T payload) {
            encoder.encode(buffer, payload);
        }

        public T decode(FriendlyByteBuf buffer) {
            return decoder.decode(buffer);
        }

        public void handleServer(ServerPlayer player, T payload) {
            if (serverHandler == null) {
                throw new IllegalStateException("Packet " + id + " has no server handler");
            }

            serverHandler.handle(player, payload);
        }

        public void handleClient(T payload) {
            if (clientHandler == null) {
                throw new IllegalStateException("Packet " + id + " has no client handler");
            }

            clientHandler.handle(payload);
        }
    }
}
