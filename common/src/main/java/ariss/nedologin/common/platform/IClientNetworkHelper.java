package ariss.nedologin.common.platform;

public interface IClientNetworkHelper {
    void SendMessageLogin(String pwd);
    void SendMessageChangePassword(String original, String to);
}
