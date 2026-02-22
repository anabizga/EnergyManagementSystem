"use client";

import { useEffect, useState, useRef } from "react";
import SockJS from "sockjs-client";
import { Client } from "@stomp/stompjs";
import ChatMessage from "@/components/ui/ChatMessage";
import Cookies from "js-cookie";

export default function AdminChatPage() {
  const [activeUser, setActiveUser] = useState(null);
  const [messages, setMessages] = useState({});
  const [input, setInput] = useState("");
  const bottomRef = useRef(null);

  useEffect(() => {
    bottomRef.current?.scrollIntoView({ behavior: "smooth" });
  }, [messages, activeUser]);

  useEffect(() => {
    const socket = new SockJS("http://104.198.208.215:8085/ws");
    const stomp = new Client({
      webSocketFactory: () => socket,
      reconnectDelay: 5000,
      debug: (msg) => console.log("[STOMP ADMIN]", msg),
      onConnect: () => {
        console.log("[ADMIN] Connected to WS");
        stomp.subscribe(`/topic/support/admin`, (msg) => {
          const data = JSON.parse(msg.body);
          const userId = data.userId;

          console.log("[ADMIN] Received message:", data);

          setMessages((prev) => ({
            ...prev,
            [userId]: [
              ...(prev[userId] || []),
              { sender: "user", text: data.content },
            ],
          }));
        });
      },
    });

    stomp.activate();
    return () => stomp.deactivate();
  }, []);

  const users = Object.keys(messages);

  useEffect(() => {
    if (!activeUser && users.length > 0) {
      setActiveUser(users[0]);
    }
  }, [users, activeUser]);

  const sendMessage = async () => {
    if (!input.trim() || !activeUser) return;

    const msg = input;
    setInput("");

    setMessages((prev) => ({
      ...prev,
      [activeUser]: [
        ...(prev[activeUser] || []),
        { sender: "admin", text: msg },
      ],
    }));

    const token = Cookies.get("token");

    await fetch("http://104.198.208.215/api/chat/forward", {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
        Authorization: `Bearer ${token}`,
      },
      credentials: "include",
      body: JSON.stringify({
        userId: activeUser,
        content: msg,
        fromAdmin: true,
      }),
    });
  };

  return (
    <div className="px-10 py-6 flex gap-6">
      <div className="w-64 bg-white shadow-lg rounded-2xl p-4">
        <h2 className="text-xl font-bold mb-4">Users</h2>

        {users.map((u) => (
          <div
            key={u}
            onClick={() => setActiveUser(u)}
            className={`cursor-pointer p-3 rounded-xl mb-2 ${
              activeUser === u
                ? "bg-blue-600 text-white"
                : "bg-gray-100 hover:bg-gray-200"
            }`}
          >
            User {u.slice(0, 8)}...
          </div>
        ))}
      </div>

      <div className="flex-1 bg-white rounded-3xl shadow-xl p-6 h-[70vh] flex flex-col">
        <h1 className="text-3xl font-semibold mb-6">
          Support <span className="text-blue-600">Dashboard</span>
        </h1>

        {activeUser ? (
          <>
            <div className="flex-1 overflow-y-auto px-4 py-2 space-y-3">
              {messages[activeUser]?.map((m, i) => (
                <ChatMessage
                  key={i}
                  sender={m.sender}
                  text={m.text}
                  isAdminView
                />
              ))}
              <div ref={bottomRef} />
            </div>

            <div className="mt-4 flex gap-3">
              <input
                value={input}
                onChange={(e) => setInput(e.target.value)}
                placeholder="Type a reply..."
                className="flex-1 rounded-xl border border-gray-300 px-4 py-3 shadow-sm text-gray-900 focus:outline-none focus:ring-2 focus:ring-blue-300"
              />

              <button
                onClick={sendMessage}
                className="bg-blue-600 text-white px-6 py-3 rounded-xl shadow-md hover:bg-blue-700 transition"
              >
                Send
              </button>
            </div>
          </>
        ) : (
          <div className="text-gray-400">Select a user to start chatting.</div>
        )}
      </div>
    </div>
  );
}
