"use client";

import { useEffect } from "react";
import { Client } from "@stomp/stompjs";
import SockJS from "sockjs-client";
import { toast } from "react-toastify";

export default function useOverconsumptionNotifications(currentUserId) {
  useEffect(() => {
    console.log("Current userId =", currentUserId);

    if (!currentUserId) {
      console.log("No userId, skipping WS");
      return;
    }

    const socket = new SockJS("http://104.198.208.215:8085/ws");
    console.log("Connecting to WS...");

    const stompClient = new Client({
      webSocketFactory: () => socket,
      debug: (msg) => console.log("[STOMP]", msg),
      onConnect: () => {
        console.log("Connected to WebSocket!");

        const destination = `/topic/overconsumption/user/${currentUserId}`;
        console.log("Subscribing to:", destination);

        stompClient.subscribe(destination, (msg) => {
          console.log("Notification received:", msg.body);
          const alert = JSON.parse(msg.body);

          toast.error(
            `Overconsumption detected on device ${alert.deviceId}: ${alert.consumption} kWh exceeds ${alert.maxAllowed} kWh`
          );
        });
      },
      onStompError: (frame) => console.error("Broker error:", frame),
      onWebSocketError: (e) => console.error("WS error:", e),
    });

    stompClient.activate();

    return () => stompClient.deactivate();
  }, [currentUserId]);
}
