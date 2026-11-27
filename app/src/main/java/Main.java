import com.plovdev.pornviewer.security.PVSecurityManager;
import com.plovdev.pornviewer.security.RegisteredSecurityModule;

void main() {
    PVSecurityManager.initSecurity();

    PVSecurityManager.getPassword(RegisteredSecurityModule.PVVF_SUPPORT);
}