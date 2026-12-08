package cz.failversion;
import com.google.inject.Inject;import com.velocitypowered.api.proxy.ProxyServer;import com.velocitypowered.api.event.Subscribe;import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;import com.velocitypowered.api.event.connection.LoginEvent;import com.velocitypowered.api.plugin.annotation.DataDirectory;import net.kyori.adventure.text.Component;import java.nio.file.Path;import java.time.Duration;import org.slf4j.Logger;
public final class ProxyPlugin {
 private final ProxyServer proxy;private final Core core;
 @Inject public ProxyPlugin(ProxyServer proxy,Logger logger,@DataDirectory Path data){this.proxy=proxy;core=new Core(data,logger::info);}
 @Subscribe public void init(ProxyInitializeEvent e){try{core.config();core.installBundled();}catch(Exception ex){throw new IllegalStateException(ex);}proxy.getScheduler().buildTask(this,core::update).repeat(Duration.ofMinutes(15)).schedule();}
 @Subscribe public void login(LoginEvent e){String name=e.getPlayer().getProtocolVersion().getVersionIntroducedIn();if(!core.allowed(name))e.setResult(com.velocitypowered.api.event.ResultedEvent.ComponentResult.denied(Component.text(core.msg("blocked"))));}
}
