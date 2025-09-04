package cn.granitech.interceptor;

import org.springframework.util.StreamUtils;

import javax.servlet.ReadListener;
import javax.servlet.ServletInputStream;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletRequestWrapper;
import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStreamReader;

/**
 * 处理请求体不能重复读取问题
 *
 * @Author KanXiangGui
 * @Date 2023/10/7
 * @Description
 */
public class BodyServletRequestWrapper extends HttpServletRequestWrapper {
    private byte[] requestBody = null;// 用于将流保存下来

    public BodyServletRequestWrapper(HttpServletRequest request) throws IOException {
        super(request);
        requestBody = StreamUtils.copyToByteArray(request.getInputStream());
    }

    /**
     * description: 提供获取requestBody的方法
     */
    public byte[] getRequestBody() {
        return requestBody;
    }

    @Override
    public ServletInputStream getInputStream() throws IOException {
        // 读取 requestBody 中的数据
        final ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(requestBody);

        return new ServletInputStream() {
            @Override
            public boolean isFinished() {
                return false;
            }

            @Override
            public boolean isReady() {
                return false;
            }

            @Override
            public void setReadListener(ReadListener readListener) {

            }

            @Override
            public int read() {
                return byteArrayInputStream.read();
            }
        };
    }

    @Override
    public BufferedReader getReader() throws IOException {
        return new BufferedReader(new InputStreamReader(getInputStream()));
    }


}
