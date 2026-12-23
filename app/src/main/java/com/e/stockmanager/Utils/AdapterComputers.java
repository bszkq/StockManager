package com.e.stockmanager.Utils;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.e.stockmanager.R;

import java.util.ArrayList;

public class AdapterComputers extends BaseAdapter {
    private final LayoutInflater inflater;
    private final ArrayList<ListComputers> computers;

    public AdapterComputers(Context context, ArrayList<ListComputers> computers) {
        this.inflater = LayoutInflater.from(context);
        this.computers = computers;
    }

    @Override
    public int getCount() {
        return computers.size();
    }

    @Override
    public ListComputers getItem(int position) {
        return computers.get(position);
    }

    @Override
    public long getItemId(int position) {
        return getItem(position).getId();
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = inflater.inflate(R.layout.computer_list, parent, false);
            holder = new ViewHolder(convertView);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        ListComputers computer = getItem(position);
        holder.name.setText(computer.getName());
        holder.model.setText(computer.getModel());
        holder.serialNumber.setText(computer.getSerialNumber());
        holder.description.setText(computer.getDescription());
        holder.quantity.setText(String.valueOf(computer.getQuantity()));
        return convertView;
    }

    private static final class ViewHolder {
        final TextView name;
        final TextView model;
        final TextView serialNumber;
        final TextView description;
        final TextView quantity;

        ViewHolder(View view) {
            name = view.findViewById(R.id.computer_list_name);
            model = view.findViewById(R.id.computer_list_model);
            serialNumber = view.findViewById(R.id.computer_list_serial);
            description = view.findViewById(R.id.computer_list_description);
            quantity = view.findViewById(R.id.computer_list_quantity);
        }
    }
}
