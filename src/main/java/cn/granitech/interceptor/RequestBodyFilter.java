package cn.granitech.interceptor;

import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;

/**
 * 处理请求体不能重复读取问题
 *
 * @Author KanXiangGui
 * @Date 2023/10/7
 * @Description
 */
public class RequestBodyFilter implements Filter {

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain chain) throws IOException, ServletException {
        ServletRequest requestWrapper = null;
        if (servletRequest instanceof HttpServletRequest) {
            requestWrapper = new BodyServletRequestWrapper((HttpServletRequest) servletRequest);
        }
        if (requestWrapper == null) {
            chain.doFilter(servletRequest, servletResponse);
        } else {
            chain.doFilter(requestWrapper, servletResponse);
        }
    }


}
