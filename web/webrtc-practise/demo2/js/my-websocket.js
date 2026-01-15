// 页面加载完成后连接 WebSocket
window.onload = function () {
    connectWebSocket();
};

//页面关闭或者刷新后的处理
window.addEventListener('beforeunload', function (event) {
    if (wsConnection && wsConnection.readyState === WebSocket.OPEN) {
        handlerLeave()
    }
});


function connectWebSocket() {
    try {
        wsConnection = new WebSocket('ws://42.194.163.166:7800/websocket/' + userId);

        wsConnection.onopen = function (event) {
            onOpen()
        };

        wsConnection.onmessage = function (event) {
            // 在这里处理接收到的消息
            onMessage(event);
        };

        wsConnection.onclose = function (event) {
            // 在这里处理连接关闭的逻辑
            closeWebSocket()
        };

        wsConnection.onerror = function (error) {
            // 在这里处理连接错误
        };
    } catch (e) {
        console.error('Error connecting to WebSocket:', e);
    }
}

//实现websocket连接成功的onOpen
function onOpen() {
    console.log("Connected to WebSocket server")
}

//实现接收到websocket消息的方法
function onMessage(event) {
    console.log("receive message:" + event.data)
    let jsonMessage = JSON.parse(event.data);
    switch (jsonMessage.cmd) {
        //响应有新人添加进来了
        case SIGNAL_TYPE_NEW_PEER:
            handleNewPeer(jsonMessage)
            break;
        //响应当前房间还有其他人
        case SIGNAL_TYPE_RESP_JOIN:
            handleRespJoin(jsonMessage)
            break;
        //响应有人离开房间
        case SIGNAL_TYPE_PEER_LEAVE:
            handlePeerLeave(jsonMessage)
            break;
        //响应接收到offer
        case SIGNAL_TYPE_OFFER:
            handleRemoteOffer(jsonMessage)
            break;
        //接收到对方的answer
        case SIGNAL_TYPE_ANSWER:
            handleRemoteAnswer(jsonMessage)
            break;
        //接收到对方的candidate
        case SIGNAL_TYPE_CANDIDATE:
            handleRemoteCandidate(jsonMessage)
            break;
    }
}

//接收到对方发送的offer
function handleRemoteOffer(message) {
    console.log("收到对端的offer")
    if (pc == null) {
        createOffer();
    }
    console.log(message.msg)
    console.log("offer日志打印完毕")
    pc.setRemoteDescription(JSON.parse(message.msg));
    doAnswer();
}

//响应当前房间有其他人后创建offer发送给对方
function doAnswer() {
    pc.createAnswer().then(handleCreateAnswerAndSendMessage).catch(handleCreateAnswerError);
}

//创建answer并且发送给对方
function handleCreateAnswerAndSendMessage(session) {
    pc.setLocalDescription(session).then(function () {
        console.log("createOfferAndSendMessage")
        const msg = {
            "cmd": SIGNAL_TYPE_ANSWER,
            "userId": userId,
            "roomId": roomId,
            "remoteUserId": remoteUserId,
            "msg": JSON.stringify(session)
        };
        console.log("send offer:" + msg)
        sendMessage(JSON.stringify(msg));
    }).catch(function (error) {
        console.error('Error creating offer:', error);
    })
}

//创建answer失败
function handleCreateAnswerError(error) {
    console.error('Error creating answer:', error)
}


//接收到对方发送的answer
function handleRemoteAnswer(message) {
    console.log("收到对端的answer")
    pc.setRemoteDescription(JSON.parse(message.msg));
}

//接收到对方发送的candidate
function handleRemoteCandidate(message) {
    console.log("收到对端的candidate")
    pc.addIceCandidate(JSON.parse(message.msg))
}

//通知当前用户有人离开

function handlePeerLeave(message) {
    console.log("当前房间有人离开,remoteUserId:" + message.remoteUserId)
    remoteUserId = message.remoteUserId
    // doOffer();
}

//通知当前用户有人加入房间
function handleNewPeer(message) {
    console.log("当前房间有新人加入,remoteUserId:" + message.remoteUserId)
    remoteUserId = message.remoteUserId
    doOffer();
}

//响应当前房间有其他人后创建offer发送给对方
function doOffer() {
    if (pc == null) {
        createOffer();
    }
    pc.createOffer().then(handleCreateOfferAndSendMessage).catch(handleCreateOfferError);
}

//创建offer并且发送给对方
function handleCreateOfferAndSendMessage(session) {
    pc.setLocalDescription(session).then(function () {
        console.log("createOfferAndSendMessage")
        const msg = {
            "cmd": SIGNAL_TYPE_OFFER,
            "userId": userId,
            "roomId": roomId,
            "remoteUserId": remoteUserId,
            "msg": JSON.stringify(session)
        };
        console.log("send offer:" + msg)
        sendMessage(JSON.stringify(msg));
    }).catch(function (error) {
        console.error('Error creating offer:', error);
    })
}

//创建offer失败
function handleCreateOfferError(error) {
    console.error('Error creating offer:', error)
}

//创建offer
function createOffer() {
    pc = new RTCPeerConnection();
    pc.onicecandidate = handleIceCandidate;
    pc.ontrack = handleRemoteStreamAdd;
    localVideoStream.getTracks().forEach(track => pc.addTrack(track, localVideoStream));
}

//
function handleIceCandidate(event) {
    console.log("handleIceCandidate")
    if (event.candidate) {
        const msg = {
            "cmd": SIGNAL_TYPE_CANDIDATE,
            "userId": userId,
            "roomId": roomId,
            "remoteUserId": remoteUserId,
            "msg": JSON.stringify(event.candidate)
        };
        console.log("send candidate:" + msg)
        sendMessage(JSON.stringify(msg));
    }
}

//
function handleRemoteStreamAdd(event) {
    console.log("handleRemoteStreamAdd")
    remoteVideoStream = event.streams[0];
    remoteVideo.srcObject = remoteVideoStream;
}

//通知当前用户当前房间还有其他人
function handleRespJoin(message) {
    console.log("当前房间还存在其他人,remoteUserId:" + message.remoteUserId)
    remoteUserId = message.remoteUserId
}

function handlerLeave() {
    const leaveMessage = {
        cmd: SIGNAL_TYPE_LEAVE,
        userId: userId,
        roomId: roomId
    };
    sendMessage(JSON.stringify(leaveMessage));
}


function sendMessage(message) {
    // 在这里实现发送消息的逻辑
    wsConnection.send(message)
}

function closeWebSocket() {
    if (wsConnection) {
        wsConnection.close();
    }
}