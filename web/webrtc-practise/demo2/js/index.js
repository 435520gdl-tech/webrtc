let localVideo = document.getElementById("localVideo");
let remoteVideo = document.getElementById("remoteVideo");
let roomId = 0;
let localVideoStream = null;
let remoteVideoStream = null;
//本地用户Id
let userId = Math.random().toString(36).substring(2)
//对端用户id
let remoteUserId = -1
// WebSocket 连接
let wsConnection;
//创建peerConnection
let pc = null;


const SIGNAL_TYPE_JOIN = "join"
const SIGNAL_TYPE_RESP_JOIN = "resp-join"
const SIGNAL_TYPE_LEAVE = "leave"
const SIGNAL_TYPE_NEW_PEER = "new-peer"
const SIGNAL_TYPE_PEER_LEAVE = "peer-leave"
const SIGNAL_TYPE_OFFER = "offer"
const SIGNAL_TYPE_ANSWER = "answer"
const SIGNAL_TYPE_CANDIDATE = "candidate"

//点击按钮加入触发的方法
function joinMethod() {
    //获取用户输入的房间id
    roomId = document.getElementById("roomId").value;
    if (roomId == null || roomId === "" || roomId === "请输入房间号") {
        alert("请输入房间号")
        return;
    }
    //初始化本地视频流
    initLocalVideo();
}

//初始化本地视频流
function initLocalVideo() {
    navigator.mediaDevices
        .getUserMedia({video: true, audio: true})
        .then(openLocalVideoStream)
        .catch(function (error) {
            console.error('Error accessing media devices:', error);
            alert('打开本地视频流失败：' + error.name);
        })
}

//打开本地视频流
function openLocalVideoStream(stream) {
    doJoin();
    localVideo.srcObject = stream;
    localVideoStream = stream;
}

//加入房间
function doJoin() {
    let msg = {
        "cmd": SIGNAL_TYPE_JOIN,
        "roomId": roomId,
        "userId": userId
    }
    console.log("userId：" + userId)
    let sendMsg = JSON.stringify(msg);
    sendMessage(sendMsg)
}

//点击按钮离开触发的方法
function leaveMethod() {
    doLeave()
}

//自己离开房间
function doLeave() {
    //发送离开的消息
    handlerLeave()
    //关闭本地视频流
    closeLocalVideoStream()
}

//关闭本地视频流
function closeLocalVideoStream() {
    localVideo.srcObject = null;
    localVideoStream = null;
}




