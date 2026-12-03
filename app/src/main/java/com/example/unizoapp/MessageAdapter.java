package com.example.unizoapp;

import android.content.Context;
import android.database.Cursor;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

/**
 * Projet : UNIZO
 * Fichier : MessageAdapter.java (Lot D - Messagerie)
 * Description : Adaptateur pour afficher les bulles de messages envoyés et reçus dans le chat
 * Responsable(s) : Imane Benaddi, Lina Belarbi, Achraf Rharrab, Obaid Ait Mattou
 */
public class MessageAdapter extends BaseAdapter {

    private final Context context;
    private final Cursor cursor;
    private final long currentUserId;

    public MessageAdapter(Context context, Cursor cursor, long currentUserId) {
        this.context = context;
        this.cursor = cursor;
        this.currentUserId = currentUserId;
    }

    @Override
    public int getCount() {
        return cursor != null ? cursor.getCount() : 0;
    }

    @Override
    public Object getItem(int position) {
        if (cursor != null && cursor.moveToPosition(position)) {
            return cursor;
        }
        return null;
    }

    @Override
    public long getItemId(int position) {
        if (cursor != null && cursor.moveToPosition(position)) {
            return cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_MSG_ID));
        }
        return 0;
    }

    @Override
    public int getItemViewType(int position) {
        if (cursor != null && cursor.moveToPosition(position)) {
            long senderId = cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_MSG_SENDER_ID));
            return senderId == currentUserId ? 0 : 1; // 0 = envoyé, 1 = reçu
        }
        return 0;
    }

    @Override
    public int getViewTypeCount() {
        return 2;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        int viewType = getItemViewType(position);
        if (convertView == null) {
            if (viewType == 0) {
                convertView = LayoutInflater.from(context).inflate(R.layout.item_message_sent, parent, false);
            } else {
                convertView = LayoutInflater.from(context).inflate(R.layout.item_message_received, parent, false);
            }
        }

        if (cursor == null || !cursor.moveToPosition(position)) {
            return convertView;
        }

        String messageText = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_MSG_TEXT));
        String timestamp = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_MSG_TIMESTAMP));

        TextView tvText = convertView.findViewById(R.id.tv_message_text);
        TextView tvTime = convertView.findViewById(R.id.tv_message_time);

        tvText.setText(messageText);
        tvTime.setText(timestamp != null ? timestamp : "14:32");

        return convertView;
    }
}