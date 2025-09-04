package cn.granitech.interceptor;

import cn.granitech.business.service.UserService;
import cn.granitech.util.SpringHelper;
import cn.granitech.web.constant.SessionNames;
import org.springframework.web.context.support.SpringBeanAutowiringSupport;

import javax.servlet.annotation.WebListener;
import javax.servlet.http.HttpSessionEvent;
import javax.servlet.http.HttpSessionListener;

/**
 * session 超时 监听
 * @author ad
 *
 */
@WebListener
public class SessionListener implements HttpSessionListener {

	@Override
	public void sessionDestroyed(HttpSessionEvent se) {
		UserService userService = SpringHelper.getBean(UserService.class);
		userService.updateLoginLog(se.getSession().getId(),"登录超时");
		SessionFingerprint.removeFingerprint(se.getSession());
	}

	@Override
	public void sessionCreated(HttpSessionEvent se) {
	}
	public SessionListener() {
	}
}
