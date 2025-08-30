// In-memory database simulation

// Users are identified by their wallet address. We might store profile info here later.
const users = [
    { walletAddress: '5xAbC...', profile: {} },
];

// Rooms can be public or private. Private rooms have a join code.
const rooms = [
    { id: '1', name: 'General Chat', isPrivate: false, messages: [] },
    { id: '2', name: 'Secret Gaming Lair', isPrivate: true, joinCode: 'aB3x9kLp', messages: [] }
];

// Messages are associated with a room and a user.
const messages = [
    { id: '101', roomId: '1', userWalletAddress: '5xAbC...', text: 'Welcome to the chat!', timestamp: new Date() }
];

// Helper to generate a random 8-character alphanumeric code for private rooms
const generateJoinCode = () => {
    return Math.random().toString(36).substring(2, 10);
};

module.exports = {
    users,
    rooms,
    messages,
    generateJoinCode,
};
