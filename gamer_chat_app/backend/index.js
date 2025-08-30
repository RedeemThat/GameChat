const express = require('express');
const http = require('http');
const WebSocket = require('ws');
const chatRoutes = require('./routes');

const app = express();
const server = http.createServer(app);
const wss = new WebSocket.Server({ server });

// Middleware
app.use(express.json());

// API Routes
app.use('/api', chatRoutes.router);

// WebSocket connection logic
wss.on('connection', ws => {
    console.log('Client connected');

    // When a message is received from a client (e.g., for joining a specific room channel)
    ws.on('message', message => {
        const data = JSON.parse(message);
        // Add ws to a room-specific list
        if (data.type === 'join' && data.roomId) {
            ws.roomId = data.roomId;
            console.log(`Client joined room ${ws.roomId}`);
        }
    });

    ws.on('close', () => {
        console.log('Client disconnected');
    });
});

// Add broadcast function to the app instance to be used by routes
app.set('wss', wss);

const PORT = process.env.PORT || 3000;
server.listen(PORT, () => {
    console.log(`Server is running on port ${PORT}`);
});
