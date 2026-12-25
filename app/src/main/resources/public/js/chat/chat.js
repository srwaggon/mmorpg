export class ChatController {
  constructor({isJoined, onSendChat}) {
    this.container = document.getElementById("chatContainer");
    this.logElement = document.getElementById("chatLog");
    this.inputElement = document.getElementById("chatInput");
    this.isTyping = false;

    window.addEventListener("keydown", (keyboardEvent) => {
      if (!isJoined() || keyboardEvent.code !== "Enter") {
        return;
      }

      keyboardEvent.preventDefault();
      if (!this.isTyping) {
        this.#openInput();
      } else {
        this.#submitAndClose(onSendChat);
      }
    });

    this.inputElement.addEventListener("blur", () => {
      this.isTyping = false;
      this.inputElement.style.display = "none";
    });
  }

  show() {
    this.container.style.display = "flex";
  }

  appendMessage({channelId, senderName, colorHex, text}) {
    const line = document.createElement("div");
    line.style.color = colorHex || "#f8fafc";
    line.style.textShadow = "1px 1px 1px #000";


    line.textContent = this.#formatChatMessage({ channelId, senderName, text });
    this.logElement.appendChild(line);

    while (this.logElement.children.length > 50) {
      this.logElement.removeChild(this.logElement.firstChild);
    }
    this.logElement.scrollTop = this.logElement.scrollHeight;
  }

  #formatChatMessage({ channelId, senderName, text}) {
    const prefix = this.#formatChatPrefix({channelId, senderName});
    return `${prefix}${text}`
  }

  #formatChatPrefix({channelId, senderName}) {
    return channelId === "SYSTEM" ? "[System] " : `[${channelId}] ${senderName}: `;
  }

  #openInput() {
    this.isTyping = true;
    this.inputElement.style.display = "block";
    this.inputElement.focus();
  }

  #submitAndClose(onSendChat) {
    const message = this.inputElement.value.trim();
    this.inputElement.value = "";
    this.isTyping = false;
    this.inputElement.style.display = "none";

    if (message) {
      onSendChat(message);
    }
  }
}
