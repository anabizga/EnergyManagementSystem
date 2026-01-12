"use client";

import { useEffect, useState, useRef } from "react";
import { useUser } from "@/app/context/UserContext";
import SockJS from "sockjs-client";
import { Client } from "@stomp/stompjs";
import Cookies from "js-cookie";

export default function ChatClient() {
  const { user } = useUser();
  const [messages, setMessages] = useState([]);
  const [input, setInput] = useState("");
  const endRef = useRef(null);

  useEffect(() => {
    endRef.current?.scrollIntoView({ behavior: "smooth" });
  }, [messages]);

  useEffect(() => {
    if (!user?.id) return;

    const socket = new SockJS("http://104.198.208.215:8085/ws");
    const stomp = new Client({
      webSocketFactory: () => socket,
      reconnectDelay: 2000,
      onConnect: () => {
        stomp.subscribe(`/topic/chat/${user.id}`, (msg) => {
          const data = JSON.parse(msg.body);
          setMessages((prev) => [
            ...prev,
            { sender: "ai", text: data.response },
          ]);
        });
      },
    });

    stomp.activate();
    return () => stomp.deactivate();
  }, [user]);

  const sendMessage = async () => {
    if (!input.trim()) return;

    const token = Cookies.get("token");

    setMessages((prev) => [...prev, { sender: "user", text: input }]);

    await fetch(
      `http://104.198.208.215/api/chat/send?userId=${
        user.id
      }&message=${encodeURIComponent(input)}`,
      {
        method: "POST",
        headers: { Authorization: `Bearer ${token}` },
        credentials: "include",
      }
    );

    setInput("");
  };

  return (
    <div className="p-10 h-full">
      <h1 className="text-4xl font-bold mb-6 text-gray-900">
        Customer <span className="text-blue-600">Support</span>
      </h1>

      <div className="w-full max-w-3xl bg-white rounded-3xl shadow-xl mx-auto flex flex-col h-[70vh] p-6">
        <div className="flex-1 overflow-y-auto space-y-4 pr-2">
          {messages.map((m, i) => (
            <div
              key={i}
              className={`flex ${
                m.sender === "user" ? "justify-end" : "justify-start"
              }`}
            >
              <div
                className={`px-4 py-3 max-w-[75%] rounded-2xl text-sm shadow-md ${
                  m.sender === "user"
                    ? "bg-blue-600 text-white rounded-br-none"
                    : "bg-gray-100 text-gray-800 rounded-bl-none"
                }`}
              >
                {m.text}
              </div>
            </div>
          ))}
          <div ref={endRef} />
        </div>

        <div className="mt-4 flex gap-3">
          <input
            spellCheck={false}
            autoComplete="off"
            value={input}
            onChange={(e) => setInput(e.target.value)}
            onKeyDown={(e) => e.key === "Enter" && sendMessage()}
            className="flex-1 px-4 py-3 rounded-xl border border-gray-300
                        text-gray-800 text-[15px] bg-white shadow-sm
                        focus:ring-2 focus:ring-blue-400 outline-none"
            placeholder="Type your message..."
          />

          <button
            onClick={sendMessage}
            className="px-6 bg-blue-600 text-white rounded-xl shadow hover:bg-blue-700 transition"
          >
            Send
          </button>
        </div>
      </div>
    </div>
  );
}
