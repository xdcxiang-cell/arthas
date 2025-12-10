package com.alibaba.arthas.lite.controller;

import com.alibaba.arthas.lite.service.SessionService;
import com.alibaba.arthas.lite.vo.SessionVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * 会话管理控制器层
 */
@RestController
@RequestMapping("/api/session")
public class SessionController {

    @Autowired
    private SessionService sessionService;

    /**
     * 创建会话
     */
    @PostMapping
    public ResponseResult<SessionVO> createSession(@RequestBody SessionVO sessionVO) {
        try {
            if (sessionVO.getSessionId() == null || sessionVO.getSessionId().isEmpty()) {
                sessionVO.setSessionId(UUID.randomUUID().toString());
            }
            SessionVO result = sessionService.createSession(sessionVO);
            return ResponseResult.success(result);
        } catch (Exception e) {
            return ResponseResult.fail("创建会话失败: " + e.getMessage());
        }
    }

    /**
     * 根据ID查询会话
     */
    @GetMapping("/{id}")
    public ResponseResult<SessionVO> getSessionById(@PathVariable Long id) {
        try {
            SessionVO sessionVO = sessionService.getSessionById(id);
            if (sessionVO == null) {
                return ResponseResult.fail("会话不存在");
            }
            return ResponseResult.success(sessionVO);
        } catch (Exception e) {
            return ResponseResult.fail("查询会话失败: " + e.getMessage());
        }
    }

    /**
     * 根据会话ID查询会话
     */
    @GetMapping("/sessionId/{sessionId}")
    public ResponseResult<SessionVO> getSessionBySessionId(@PathVariable String sessionId) {
        try {
            SessionVO sessionVO = sessionService.getSessionBySessionId(sessionId);
            if (sessionVO == null) {
                return ResponseResult.fail("会话不存在");
            }
            return ResponseResult.success(sessionVO);
        } catch (Exception e) {
            return ResponseResult.fail("查询会话失败: " + e.getMessage());
        }
    }

    /**
     * 查询所有活跃会话
     */
    @GetMapping("/active")
    public ResponseResult<List<SessionVO>> listActiveSessions() {
        try {
            List<SessionVO> sessionVOList = sessionService.listActiveSessions();
            return ResponseResult.success(sessionVOList);
        } catch (Exception e) {
            return ResponseResult.fail("查询活跃会话失败: " + e.getMessage());
        }
    }

    /**
     * 更新会话
     */
    @PutMapping
    public ResponseResult<Boolean> updateSession(@RequestBody SessionVO sessionVO) {
        try {
            boolean success = sessionService.updateSession(sessionVO);
            return ResponseResult.success(success);
        } catch (Exception e) {
            return ResponseResult.fail("更新会话失败: " + e.getMessage());
        }
    }

    /**
     * 关闭会话
     */
    @PutMapping("/{id}/close")
    public ResponseResult<Boolean> closeSession(@PathVariable Long id) {
        try {
            boolean success = sessionService.closeSession(id);
            return ResponseResult.success(success);
        } catch (Exception e) {
            return ResponseResult.fail("关闭会话失败: " + e.getMessage());
        }
    }

    /**
     * 删除会话
     */
    @DeleteMapping("/{id}")
    public ResponseResult<Boolean> deleteSession(@PathVariable Long id) {
        try {
            boolean success = sessionService.deleteSession(id);
            return ResponseResult.success(success);
        } catch (Exception e) {
            return ResponseResult.fail("删除会话失败: " + e.getMessage());
        }
    }

    /**
     * 通用响应结果
     */
    public static class ResponseResult<T> {
        private int code;
        private String message;
        private T data;

        private ResponseResult(int code, String message, T data) {
            this.code = code;
            this.message = message;
            this.data = data;
        }

        public static <T> ResponseResult<T> success(T data) {
            return new ResponseResult<>(200, "success", data);
        }

        public static <T> ResponseResult<T> fail(String message) {
            return new ResponseResult<>(500, message, null);
        }

        public int getCode() {
            return code;
        }

        public void setCode(int code) {
            this.code = code;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }

        public T getData() {
            return data;
        }

        public void setData(T data) {
            this.data = data;
        }
    }
}
