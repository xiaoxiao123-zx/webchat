const WebSocket = require('ws');
const ChatController = require('./controller/ChatController');

const wss = new WebSocket.Server({ port: 8080 });
console.log('WebSocket 服务启动：ws://localhost:8080');

wss.on('connection', (ws) => {
    console.log('新客户端连接');

    ws.on('message', (data) => {
        ChatController.handleMessage(ws, data);
    });

    ws.on('close', () => {
        ChatController.handleClose(ws);
    });
});