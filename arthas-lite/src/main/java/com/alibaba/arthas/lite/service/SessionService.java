package com.alibaba.arthas.lite.service;

import com.alibaba.arthas.lite.dao.SessionDAO;
import com.alibaba.arthas.lite.domain.SessionDO;
import com.alibaba.arthas.lite.vo.SessionVO;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 会话管理业务逻辑层
 */
@Service
public class SessionService {

    @Resource
    private SessionDAO sessionDAO;

    /**
     * 创建会话
     */
    public SessionVO createSession(SessionVO sessionVO) {
        SessionDO sessionDO = new SessionDO();
        BeanUtils.copyProperties(sessionVO, sessionDO);
        sessionDO.setCreateTime(System.currentTimeMillis());
        sessionDO.setUpdateTime(System.currentTimeMillis());
        sessionDO.setStatus(1); // 1: 活跃
        
        sessionDAO.insert(sessionDO);
        
        SessionVO result = new SessionVO();
        BeanUtils.copyProperties(sessionDO, result);
        return result;
    }

    /**
     * 根据ID查询会话
     */
    public SessionVO getSessionById(Long id) {
        SessionDO sessionDO = sessionDAO.selectById(id);
        if (sessionDO == null) {
            return null;
        }
        
        SessionVO sessionVO = new SessionVO();
        BeanUtils.copyProperties(sessionDO, sessionVO);
        return sessionVO;
    }

    /**
     * 根据会话ID查询会话
     */
    public SessionVO getSessionBySessionId(String sessionId) {
        SessionDO sessionDO = sessionDAO.selectBySessionId(sessionId);
        if (sessionDO == null) {
            return null;
        }
        
        SessionVO sessionVO = new SessionVO();
        BeanUtils.copyProperties(sessionDO, sessionVO);
        return sessionVO;
    }

    /**
     * 查询所有活跃会话
     */
    public List<SessionVO> listActiveSessions() {
        List<SessionDO> sessionDOList = sessionDAO.selectActiveSessions();
        return sessionDOList.stream().map(sessionDO -> {
            SessionVO sessionVO = new SessionVO();
            BeanUtils.copyProperties(sessionDO, sessionVO);
            return sessionVO;
        }).collect(Collectors.toList());
    }

    /**
     * 更新会话
     */
    public boolean updateSession(SessionVO sessionVO) {
        SessionDO sessionDO = new SessionDO();
        BeanUtils.copyProperties(sessionVO, sessionDO);
        sessionDO.setUpdateTime(System.currentTimeMillis());
        
        return sessionDAO.updateById(sessionDO) > 0;
    }

    /**
     * 关闭会话
     */
    public boolean closeSession(Long id) {
        SessionDO sessionDO = new SessionDO();
        sessionDO.setId(id);
        sessionDO.setStatus(0); // 0: 关闭
        sessionDO.setUpdateTime(System.currentTimeMillis());
        
        return sessionDAO.updateById(sessionDO) > 0;
    }

    /**
     * 删除会话
     */
    public boolean deleteSession(Long id) {
        return sessionDAO.deleteById(id) > 0;
    }
}
