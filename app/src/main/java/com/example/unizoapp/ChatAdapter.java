package com.example.unizoapp;

import android.content.Context;
import android.database.Cursor;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CursorAdapter;
import android.widget.TextView;

/**
 * Adaptateur pour afficher les bulles de messages envoyés et reçus dans ChatActivity.
 */
public class ChatAdapter extends CursorAdapter {

    private static final int TYPE_SENT = 0;
    private static final int TYPE_RECEIVED = 1;

    private final long currentUserId;

    public ChatAdapter(Context context, Cursor cursor, long currentUserId) {
        super(context, cursor, 0);
        this.currentUserId = currentUserId;
    }

    @Override
    public int getViewTypeCount() {
        return 2;
    }

    @Override
    public int getItemViewType(int position) {
        Cursor cursor = getCursor();
        if (cursor != null && cursor.moveToPosition(position)) {
            long senderId = cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_MSG_SENDER_ID));
            return senderId == currentUserId ? TYPE_SENT : TYPE_RECEIVED;
        }
        return TYPE_RECEIVED;
    }

    @Override
    public View newView(Context context, Cursor cursor, ViewGroup parent) {
        long senderId = cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_MSG_SENDER_ID));
        int layoutId = (senderId == currentUserId)
                ? R.layout.item_message_sent
                : R.layout.item_message_received;
        return LayoutInflater.from(context).inflate(layoutId, parent, false);
    }

    @Override
    public void bindView(View view, Context context, Cursor cursor) {
        TextView tvText = view.findViewById(R.id.tv_message_text);
        TextView tvTime = view.findViewById(R.id.tv_message_time);

        String content = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_MSG_CONTENT));
        String timestamp = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_MSG_TIMESTAMP));

        tvText.setText(content);
        tvTime.setText(timestamp);
    }
}
