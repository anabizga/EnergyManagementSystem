"use client";

export default function ChatBox({ message, setMessage, onSend }) {
    return (
        <div className="flex gap-2 p-4 border-t bg-white">
            <input
                className="flex-1 border rounded-lg px-3 py-2 text-sm"
                placeholder="Type your message..."
                value={message}
                onChange={(e) => setMessage(e.target.value)}
                onKeyDown={(e) => e.key === "Enter" && onSend()}
            />
            <button
                onClick={onSend}
                className="bg-blue-600 text-white px-4 py-2 rounded-lg"
            >
                Send
            </button>
        </div>
    );
}
