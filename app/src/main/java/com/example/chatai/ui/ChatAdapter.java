package com.example.chatai.ui;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.view.ContextMenu;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.chatai.R;
import com.example.chatai.model.Message;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ChatAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int VIEW_TYPE_SENT = 1;
    private static final int VIEW_TYPE_RECEIVED = 2;

    private List<Message> messages = new ArrayList<>();
    private final OnMessageActionListener actionListener;

    public interface OnMessageActionListener {
        void onEditMessage(Message message, int position);
        void onDeleteMessage(Message message, int position);
    }

    public ChatAdapter(OnMessageActionListener actionListener) {
        this.actionListener = actionListener;
    }

    public void setMessages(List<Message> messages) {
        this.messages = messages;
        notifyDataSetChanged();
    }

    public void addMessage(Message message) {
        messages.add(message);
        notifyItemInserted(messages.size() - 1);
    }

    @Override
    public int getItemViewType(int position) {
        Message message = messages.get(position);
        return message.isUser() ? VIEW_TYPE_SENT : VIEW_TYPE_RECEIVED;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == VIEW_TYPE_SENT) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_message_sent, parent, false);
            return new SentMessageViewHolder(view);
        } else {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_message_received, parent, false);
            return new ReceivedMessageViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        Message message = messages.get(position);
        if (holder instanceof SentMessageViewHolder) {
            ((SentMessageViewHolder) holder).bind(message);
        } else if (holder instanceof ReceivedMessageViewHolder) {
            ((ReceivedMessageViewHolder) holder).bind(message);
        }
    }

    @Override
    public int getItemCount() {
        return messages.size();
    }

    // Base ViewHolder for common logic (Context Menu)
    abstract class BaseMessageViewHolder extends RecyclerView.ViewHolder implements View.OnCreateContextMenuListener {
        TextView messageBody;
        TextView messageTime;
        Message currentMessage;

        public BaseMessageViewHolder(@NonNull View itemView) {
            super(itemView);
            itemView.setOnCreateContextMenuListener(this);
        }

        @Override
        public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
            MenuItem copy = menu.add(Menu.NONE, 1, 1, "Copy");
            MenuItem delete = menu.add(Menu.NONE, 2, 2, "Delete");
            
            // Only allow editing user messages for realism, or both if desired. 
            // The prompt asks for "Edit message" generally.
            MenuItem edit = menu.add(Menu.NONE, 3, 3, "Edit");

            copy.setOnMenuItemClickListener(item -> {
                ClipboardManager clipboard = (ClipboardManager) v.getContext().getSystemService(Context.CLIPBOARD_SERVICE);
                ClipData clip = ClipData.newPlainText("Chat Message", currentMessage.getText());
                clipboard.setPrimaryClip(clip);
                return true;
            });

            delete.setOnMenuItemClickListener(item -> {
                actionListener.onDeleteMessage(currentMessage, getAdapterPosition());
                return true;
            });

            edit.setOnMenuItemClickListener(item -> {
                actionListener.onEditMessage(currentMessage, getAdapterPosition());
                return true;
            });
        }
        
        void bindData(Message message) {
            this.currentMessage = message;
            messageBody.setText(message.getText());
            SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.getDefault());
            messageTime.setText(sdf.format(new Date(message.getTimestamp())));
        }
    }

    class SentMessageViewHolder extends BaseMessageViewHolder {
        public SentMessageViewHolder(@NonNull View itemView) {
            super(itemView);
            messageBody = itemView.findViewById(R.id.text_message_body);
            messageTime = itemView.findViewById(R.id.text_message_time);
        }

        public void bind(Message message) {
            bindData(message);
        }
    }

    class ReceivedMessageViewHolder extends BaseMessageViewHolder {
        public ReceivedMessageViewHolder(@NonNull View itemView) {
            super(itemView);
            messageBody = itemView.findViewById(R.id.text_message_body);
            messageTime = itemView.findViewById(R.id.text_message_time);
        }

        public void bind(Message message) {
            bindData(message);
        }
    }
}