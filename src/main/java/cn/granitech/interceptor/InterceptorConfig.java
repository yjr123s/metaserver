package cn.granitech.interceptor;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.servlet.config.annotation.*;

import javax.annotation.Resource;

/**
 * @Description:
 * @Author: VDP 思南
 * @Date: 2020/8/28 13:37
 * @Version: 1.0
 */

@Configuration
public class InterceptorConfig implements WebMvcConfigurer {

    @Resource
    public LoginInterceptor getLoginInterceptor;
    @Resource
    public ApiAuthInterceptor getApiAuthInterceptor;
    @Resource
    public WebInterceptor getWebInterceptor;

    private static final String META_API = "/metaApi/*";

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        //配置静态文件路径（访问所有配置的路径都不会进入拦截器）
        String[] excludes = new String[]{"/error","/web/**","/mobile/**","/**/*.js","/**/*.css","/assets/**"};

        registry.addInterceptor(getLoginInterceptor).addPathPatterns("/*/**").excludePathPatterns(excludes).excludePathPatterns(META_API);
        //api鉴权
        registry.addInterceptor(getApiAuthInterceptor).addPathPatterns(META_API).excludePathPatterns(excludes);
        //前端页面拦截器
        registry.addInterceptor(getWebInterceptor).addPathPatterns("/web/**").addPathPatterns("/mobile/**");

        WebMvcConfigurer.super.addInterceptors(registry);
    }

    @Bean
    public FilterRegistrationBean httpServletRequestReplacedFilter() {
        FilterRegistrationBean registration = new FilterRegistrationBean();
        registration.setFilter(new RequestBodyFilter());
        registration.addUrlPatterns("/metaApi/*");
        registration.setOrder(1);
        return registration;
    }

    @Override
    public void configurePathMatch(PathMatchConfigurer configurer) {
        AntPathMatcher matcher = new AntPathMatcher();
        matcher.setCaseSensitive(false);  /* 设置@RequestMapping匹配不区分大小写 */
        configurer.setPathMatcher(matcher);
    }



    /**
     * 跨域配置
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
		/*
				registry.addMapping("/**")
//			.allowedOriginPatterns("*")
			.allowedOrigins("*") // 允许跨域请求的域名
			.allowedHeaders("*")
//			.allowedMethods("*")
			.allowedMethods("GET", "POST", "PUT", "DELETE") // 允许的请求方法
//			.maxAge(3600)
			.allowCredentials(true);
		*/
        registry.addMapping("/**")
                .allowedOrigins("*")
                .allowedHeaders("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE")
                .allowCredentials(true);
    }
}
