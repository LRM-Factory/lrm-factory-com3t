package com.senolys.com3t.io;


public class Message {
	
	private String title;
	
	private String content;
	
	private MessageType type;

	public Message(String title, String content, MessageType type) {
		super();
		this.title = title;
		this.content = content;
		this.type = type;
	}

	@Override
	public String toString() {
		return "Message [title=" + title + ", content=" + content + ", type="
				+ type + "]";
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getContent() {
		return content;
	}

	public void setContent(String content) {
		this.content = content;
	}

	public MessageType getType() {
		return type;
	}

	public void setType(MessageType type) {
		this.type = type;
	}

	
}
