export default function ChatMessage({ sender, text, isAdminView = false }) {
    let isOwnMessage;

    if (isAdminView) {
        isOwnMessage = sender === "admin";
    } else {
        isOwnMessage = sender === "user";
    }

    return (
        <div className={`flex mb-3 ${isOwnMessage ? "justify-end" : "justify-start"}`}>
            <div
                className={`px-4 py-2 max-w-[70%] rounded-xl text-sm ${
                    isOwnMessage
                        ? "bg-blue-600 text-white rounded-br-none"
                        : "bg-gray-200 text-gray-900 rounded-bl-none"
                }`}
            >
                {text}
            </div>
        </div>
    );
}
