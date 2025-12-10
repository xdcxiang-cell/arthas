package com.alibaba.arthas.lite.service;

import com.alibaba.arthas.lite.vo.SessionVO;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import javax.annotation.Resource;
import java.util.List;

/**
 * SessionService测试用例
 */
@RunWith(SpringRunner.class)
@SpringBootTest
public class SessionServiceTest {

    @Resource
    private SessionService sessionService;

    @Test
    public void testCreateSession() {
        SessionVO sessionVO = new SessionVO();
        sessionVO.setPid("12345");
        sessionVO.setClientIp("127.0.0.1");
        sessionVO.setRemark("Test session");
        
        SessionVO result = sessionService.createSession(sessionVO);
        System.out.println("Test: 创建会话成功，ID: " + result.getId());
        assert result != null;
        assert result.getSessionId() != null;
        assert result.getStatus() == 1;
    }

    @Test
    public void testGetSessionById() {
        SessionVO sessionVO = new SessionVO();
        sessionVO.setPid("67890");
        sessionVO.setClientIp("192.168.1.1");
        SessionVO created = sessionService.createSession(sessionVO);
        
        SessionVO found = sessionService.getSessionById(created.getId());
        System.out.println("Test: 查询会话成功，ID: " + found.getId());
        assert found != null;
        assert created.getSessionId().equals(found.getSessionId());
    }

    @Test
    public void testListActiveSessions() {
        List<SessionVO> sessions = sessionService.listActiveSessions();
        System.out.println("Test: 活跃会话数量: " + sessions.size());
        assert sessions != null;
    }

    @Test
    public void testCloseSession() {
        SessionVO sessionVO = new SessionVO();
        sessionVO.setPid("54321");
        SessionVO created = sessionService.createSession(sessionVO);
        
        boolean success = sessionService.closeSession(created.getId());
        System.out.println("Test: 关闭会话成功: " + success);
        assert success;
        
        SessionVO closed = sessionService.getSessionById(created.getId());
        assert closed.getStatus() == 0;
    }
}
