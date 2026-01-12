"use client";

import { useEffect, useState, useRef } from "react";
import ChatMessage from "@/components/ui/ChatMessage";
import { useUser } from "@/app/context/UserContext";
import SockJS from "sockjs-client";
import { Client } from "@stomp/stompjs";
import Cookies from "js-cookie";

export default function ChatPage() {
  const { user } = useUser();
  const [messages, setMessages] = useState([]);
  const [input, setInput] = useState("");
  const bottomRef = useRef(null);

  useEffect(() => {
    bottomRef.current?.scrollIntoView({ behavior: "smooth" });
  }, [messages]);

  useEffect(() => {
    if (!user?.id) return;

    const socket = new SockJS("http://104.198.208.215:8085/ws");
    const stomp = new Client({
      webSocketFactory: () => socket,
      reconnectDelay: 5000,
      onConnect: () => {
        stomp.subscribe(`/topic/support/user/${user.id}`, (msg) => {
          const data = JSON.parse(msg.body);

          setMessages((prev) => [
            ...prev,
            { sender: "admin", text: data.content },
          ]);
        });
      },
    });

    stomp.activate();
    return () => stomp.deactivate();
  }, [user]);

  const sendMessage = async () => {
    if (!input.trim()) return;

    const msg = input;
    setInput("");

    setMessages((prev) => [...prev, { sender: "user", text: msg }]);

    const token = Cookies.get("token");

    await fetch("http://104.198.208.215/api/chat/forward", {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
        Authorization: `Bearer ${token}`,
      },
      credentials: "include",
      body: JSON.stringify({
        userId: user.id,
        content: msg,
        fromAdmin: false,
      }),
    });
  };

  return (
    <div className="px-10 py-6">
      <h1 className="text-4xl font-bold mb-8">
        Customer <span className="text-blue-600">Support</span>
      </h1>

      <div className="bg-white rounded-3xl shadow-xl p-6 w-full max-w-5xl mx-auto h-[70vh] flex flex-col">
        {/* chat area */}
        <div className="flex-1 overflow-y-auto px-4 py-2 space-y-3">
          {messages.map((m, i) => (
            <ChatMessage key={i} sender={m.sender} text={m.text} />
          ))}
          <div ref={bottomRef} />
        </div>

        {/* input bar */}
        <div className="mt-4 flex gap-3">
          <input
            value={input}
            onChange={(e) => setInput(e.target.value)}
            placeholder="Type your message..."
            className="flex-1 rounded-xl border border-gray-300 px-4 py-3 shadow-sm text-gray-900 focus:outline-none focus:ring-2 focus:ring-blue-300"
          />

          <button
            onClick={sendMessage}
            className="bg-blue-600 text-white px-6 py-3 rounded-xl shadow-md hover:bg-blue-700 transition"
          >
            Send
          </button>
        </div>
      </div>
    </div>
  );
}
