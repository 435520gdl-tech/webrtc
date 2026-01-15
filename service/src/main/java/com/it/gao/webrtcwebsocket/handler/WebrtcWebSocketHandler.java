package com.it.gao.webrtcwebsocket.handler;

import com.alibaba.fastjson2.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Component
@Slf4j
public class WebrtcWebSocketHandler extends TextWebSocketHandler {

    private final Set<WebSocketSession> sessions = Collections.synchronizedSet(new HashSet<>());

    private final Map<String, WebSocketSession> userIdToSessionsMap = new ConcurrentHashMap<>();

    //按照房间来进行分组缓存数据
    private final Map<String, Map<String, WebSocketSession>> tableRoomMap = new ConcurrentHashMap<>();

    //加入房间
    private final String SIGNAL_TYPE_JOIN = "join";
    //响应有人加入房间
    private final String SIGNAL_TYPE_RESP_JOIN = "resp-join";
    //离开房间
    private final String SIGNAL_TYPE_LEAVE = "leave";
    //通知有人加入房间
    private final String SIGNAL_TYPE_NEW_PEER = "new-peer";
    //通知有人离开房间
    private final String SIGNAL_TYPE_PEER_LEAVE = "peer-leave";
    //发送offer
    private final String SIGNAL_TYPE_OFFER = "offer";
    //接收answer
    private final String SIGNAL_TYPE_ANSWER = "answer";
    //发送candidate
    private final String SIGNAL_TYPE_CANDIDATE = "candidate";

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        String payload = message.getPayload();
        Map messageMap = JSON.parseObject(payload, Map.class);
        String currentCmd = messageMap.get("cmd").toString();

        switch (currentCmd) {
            case SIGNAL_TYPE_JOIN:
                handleJoin(session, messageMap);
                break;
            case SIGNAL_TYPE_LEAVE:
                handlerLeave(messageMap);
                break;
            case SIGNAL_TYPE_OFFER:
                handlerOffer(messageMap);
                break;
            case SIGNAL_TYPE_ANSWER:
                handlerAnswer(messageMap);
                break;
            case SIGNAL_TYPE_CANDIDATE:
                handlerCandidate(messageMap);
                break;
        }
    }

    private void handlerCandidate(Map messageMap) {
//        System.out.println("收到candidate:" + messageMap);
        String currentRoomId = messageMap.get("roomId").toString();
        String currentUserId = messageMap.get("userId").toString();
        String candidate = messageMap.get("msg").toString();
        //查询当前房间数据
        Map<String, WebSocketSession> roomUserMap = tableRoomMap.get(currentRoomId);
        if (roomUserMap == null) {
            return;
        }
        //如果当前房间不为空，那就判断当前用户是否在房间，如果在则移除当前用户
        boolean flag = false;
        if (!roomUserMap.isEmpty()) {
            if (roomUserMap.keySet().contains(currentUserId)) {
                flag = true;
            }
        }
        if (!flag) {
            return;
        }
        roomUserMap.forEach((k, v) -> {
            if (!k.equals(currentUserId)) {
                Map<String, String> sendMessage = Map.of(
                        "cmd", SIGNAL_TYPE_CANDIDATE,
                        "remoteUserId", currentUserId,
                        "roomId", currentRoomId,
                        "msg", candidate
                );
                try {
                    v.sendMessage(new TextMessage(JSON.toJSONString(sendMessage)));
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }
        });
    }

    private void handlerAnswer(Map messageMap) {
        System.out.println("收到answer:" + messageMap);
        String currentRoomId = messageMap.get("roomId").toString();
        String currentUserId = messageMap.get("userId").toString();
        Object answer = messageMap.get("msg");
        //查询当前房间数据
        Map<String, WebSocketSession> roomUserMap = tableRoomMap.get(currentRoomId);
        if (roomUserMap == null) {
            return;
        }
        //如果当前房间不为空，那就判断当前用户是否在房间，如果在则移除当前用户
        boolean flag = false;
        if (!roomUserMap.isEmpty()) {
            if (roomUserMap.keySet().contains(currentUserId)) {
                flag = true;
            }
        }
        if (!flag) {
            return;
        }
        roomUserMap.forEach((k, v) -> {
            if (!k.equals(currentUserId)) {
                Map<String, Object> sendMessage = Map.of(
                        "cmd", SIGNAL_TYPE_ANSWER,
                        "remoteUserId", currentUserId,
                        "roomId", currentRoomId,
                        "msg", answer
                );
                try {
                    v.sendMessage(new TextMessage(JSON.toJSONString(sendMessage)));
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }
        });
    }

    private void handlerOffer(Map messageMap) {
        System.out.println("收到offer:" + messageMap);
        String currentRoomId = messageMap.get("roomId").toString();
        String currentUserId = messageMap.get("userId").toString();
        Object offer = messageMap.get("msg");
        //查询当前房间数据
        Map<String, WebSocketSession> roomUserMap = tableRoomMap.get(currentRoomId);
        if (roomUserMap == null) {
            return;
        }
        //如果当前房间不为空，那就判断当前用户是否在房间，如果在则移除当前用户
        boolean flag = false;
        if (!roomUserMap.isEmpty()) {
            if (roomUserMap.keySet().contains(currentUserId)) {
                flag = true;
            }
        }
        if (!flag) {
            return;
        }
        roomUserMap.forEach((k, v) -> {
            if (!k.equals(currentUserId)) {
                Map<String, Object> sendMessage = Map.of(
                        "cmd", SIGNAL_TYPE_OFFER,
                        "remoteUserId", currentUserId,
                        "roomId", currentRoomId,
                        "msg", offer
                );
                try {
                    v.sendMessage(new TextMessage(JSON.toJSONString(sendMessage)));
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }
        });
    }

    private void handlerLeave(Map messageMap) {
        String currentRoomId = messageMap.get("roomId").toString();
        String currentUserId = messageMap.get("userId").toString();
        //查询当前房间数据
        Map<String, WebSocketSession> roomUserMap = tableRoomMap.get(currentRoomId);
        if (roomUserMap == null) {
            return;
        }
        //如果当前房间不为空，那就判断当前用户是否在房间，如果在则移除当前用户
        boolean flag = false;
        if (!roomUserMap.isEmpty()) {
            if (roomUserMap.keySet().contains(currentUserId)) {
                flag = true;
            }
        }
        if (!flag) {
            return;
        }
        roomUserMap.remove(currentUserId);
        //如果当前房间没有人的情况下则移除房间
        if (roomUserMap.isEmpty()) {
            tableRoomMap.remove(currentRoomId);
        }
        Map<String, String> sendMessage = Map.of(
                "cmd", SIGNAL_TYPE_PEER_LEAVE,
                "remoteUserId", currentUserId,
                "roomId", currentRoomId
        );
        roomUserMap.forEach((k, v) -> {
            try {
                v.sendMessage(new TextMessage(JSON.toJSONString(sendMessage)));
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });
        //通知房间其他人有人已经离开了
    }

    private void handleJoin(WebSocketSession session, Map messageMap) throws IOException {
        String currentRoomId = messageMap.get("roomId").toString();
        String currentUserId = messageMap.get("userId").toString();
        //获取当前房间
        Map<String, WebSocketSession> roomUserMap = tableRoomMap.get(currentRoomId);
        if (roomUserMap == null) {
            roomUserMap = new HashMap<>();
            tableRoomMap.put(currentRoomId, roomUserMap);
        }
        if (roomUserMap.size() >= 2) {
            log.error("用户：{}想加入房间：{}，但是当前房间已满", currentUserId, currentRoomId);
            session.sendMessage(new TextMessage("房间已满"));
            return;
        }
        roomUserMap.put(currentUserId, session);
        if (roomUserMap.size() > 1) {
            //表示当前房间还存在其他人，得去通知另外一个人有人加入房间
            roomUserMap.forEach((k, v) -> {
                //比较当前的用户id是否一致，不一致则告诉对方有人加入房间
                if (!k.equals(currentUserId)) {
                    try {
                        Map<String, String> sendMessage1 = Map.of(
                                "cmd", SIGNAL_TYPE_NEW_PEER,
                                "remoteUserId", currentUserId,
                                "roomId", currentRoomId
                        );
                        v.sendMessage(new TextMessage(JSON.toJSONString(sendMessage1)));


                        Map<String, String> sendMessage2 = Map.of(
                                "cmd", SIGNAL_TYPE_RESP_JOIN,
                                "remoteUserId", k,
                                "roomId", currentRoomId
                        );
                        session.sendMessage(new TextMessage(JSON.toJSONString(sendMessage2)));

                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                }
            });
        }

    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        String userId = (String) session.getAttributes().get("userId");
        //存在userId的情况下
        if (userId == null) {
            System.out.println("连接缺少用户ID，关闭连接: " + session.getId());
            session.sendMessage(new TextMessage("缺少用户ID"));
            session.close();
            return;
        }
        //存入session
        sessions.add(session);
        //以用户id为key，缓存websocket的session
        userIdToSessionsMap.put(userId, session);
        //发送一条消息告诉客户端链接成功
        session.sendMessage(new TextMessage(JSON.toJSONString(Map.of("time", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()).toString()))));
        //记录日志
        System.out.println("有一个WebSocket连接已建立: " + session.getId() + ", 用户ID: " + userId);
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        // 从 sessions 集合中移除
        sessions.remove(session);
        //根据当前的sessionId获取缓存数据并且清除掉
        String sessionId = session.getId();
        // 从 sessionsMap 中移除对应的用户映射
        String userId = (String) session.getAttributes().get("userId");
        if (userId != null) {
            userIdToSessionsMap.remove(userId);
            System.out.println("WebSocket连接已关闭: " + sessionId + ", 用户ID: " + userId + ", 状态: " + status);
        } else {
            System.out.println("WebSocket连接已关闭: " + sessionId + ", 状态: " + status);
        }
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) throws Exception {
        System.out.println("WebSocket传输错误: " + exception.getMessage());
        session.close();
        sessions.remove(session);
    }
}
