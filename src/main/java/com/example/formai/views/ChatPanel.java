package com.example.formai.views;

import com.vaadin.flow.component.messages.MessageInput;
import com.vaadin.flow.component.messages.MessageList;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.upload.UploadButton;
import com.vaadin.flow.component.upload.UploadDropZone;
import com.vaadin.flow.component.upload.UploadFileList;
import com.vaadin.flow.component.upload.UploadFileListVariant;
import com.vaadin.flow.component.upload.UploadManager;

/**
 * Chat panel for the expense assistant: a message list, a "Attach receipt"
 * button with a thumbnail file list next to it, and a message input. The whole
 * layout is wrapped in an {@link UploadDropZone}, so files can also be dropped
 * anywhere onto the chat to attach them.
 */
public class ChatPanel extends UploadDropZone {

    public ChatPanel(MessageList messageList, MessageInput messageInput,
            UploadManager uploadManager) {
        super(uploadManager);

        messageList.setSizeFull();
        messageInput.setWidthFull();

        var attach = new UploadButton("Attach receipt", uploadManager);

        // Show the attached files as thumbnails next to the button.
        var fileList = new UploadFileList(uploadManager);
        fileList.addThemeVariants(UploadFileListVariant.THUMBNAILS);

        var attachBar = new HorizontalLayout(attach, fileList);
        attachBar.setWidthFull();
        attachBar.setAlignItems(HorizontalLayout.Alignment.CENTER);

        var layout = new VerticalLayout(messageList, attachBar, messageInput);
        layout.setSizeFull();
        layout.expand(messageList);

        setContent(layout);
        setSizeFull();
    }
}
