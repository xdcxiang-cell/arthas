package com.alibaba.arthas.lite.dao;

import com.alibaba.arthas.lite.domain.SessionDO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 会话管理数据库访问层
 */
@Mapper
public interface SessionDAO {

    /**
     * 插入会话
     */
    int insert(SessionDO sessionDO);

    /**
     * 根据ID查询会话
     */
    SessionDO selectById(Long id);

    /**
     * 根据会话ID查询会话
     */
    SessionDO selectBySessionId(String sessionId);

    /**
     * 查询所有活跃会话
     */
    List<SessionDO> selectActiveSessions();

    /**
     * 根据ID更新会话
     */
    int updateById(SessionDO sessionDO);

    /**
     * 根据ID删除会话
     */
    int deleteById(Long id);

    /**
     * 根据PID删除会话
     */
    int deleteByPid(String pid);
}
