const express = require('express');
const router = express.Router();
const db = require('./db');

// --- Room Management ---

// Get all public rooms
router.get('/rooms', (req, res) => {
    const publicRooms = db.rooms.filter(room => !room.isPrivate);
    res.json(publicRooms.map(r => ({ id: r.id, name: r.name })));
});

// Create a new room
router.post('/rooms', (req, res) => {
    const { name, isPrivate } = req.body;
    if (!name) {
        return res.status(400).json({ error: 'Room name is required' });
    }

    const newRoom = {
        id: (db.rooms.length + 1).toString(),
        name,
        isPrivate: !!isPrivate,
        joinCode: isPrivate ? db.generateJoinCode() : null,
        messages: []
    };

    db.rooms.push(newRoom);
    res.status(201).json(newRoom);
});

// Join a private room using a code
router.post('/rooms/join', (req, res) => {
    const { joinCode } = req.body;
    const room = db.rooms.find(r => r.isPrivate && r.joinCode === joinCode);

    if (room) {
        res.json({ id: room.id, name: room.name });
    } else {
        res.status(404).json({ error: 'Invalid join code' });
    }
});


// --- Message Management ---

// Get all messages for a specific room
router.get('/rooms/:roomId/messages', (req, res) => {
    const { roomId } = req.params;
    const room = db.rooms.find(r => r.id === roomId);

    if (room) {
        res.json(room.messages);
    } else {
        res.status(404).json({ error: 'Room not found' });
    }
});

// Post a new message to a room
router.post('/rooms/:roomId/messages', (req, res) => {
    const { roomId } = req.params;
    const { userWalletAddress, text } = req.body;

    const room = db.rooms.find(r => r.id === roomId);
    if (!room) {
        return res.status(404).json({ error: 'Room not found' });
    }
    if (!userWalletAddress || !text) {
        return res.status(400).json({ error: 'User wallet address and text are required' });
    }

    const newMessage = {
        id: (db.messages.length + 101).toString(),
        roomId,
        userWalletAddress,
        text,
        timestamp: new Date()
    };

    room.messages.push(newMessage);
    db.messages.push(newMessage);

    // Broadcast the new message to all clients in the room via WebSocket
    const wss = req.app.get('wss');
    wss.clients.forEach(client => {
        if (client.readyState === client.OPEN && client.roomId === roomId) {
            client.send(JSON.stringify({ type: 'newMessage', data: newMessage }));
        }
    });

    res.status(201).json(newMessage);
});

module.exports = { router };
