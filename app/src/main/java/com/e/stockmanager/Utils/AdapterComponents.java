package com.e.stockmanager.Utils;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.e.stockmanager.R;

import java.util.ArrayList;

public class AdapterComponents extends BaseAdapter {
    private final LayoutInflater inflater;
    private final ArrayList<ListComponents> components;

    public AdapterComponents(Context context, ArrayList<ListComponents> components) {
        this.inflater = LayoutInflater.from(context);
        this.components = components;
    }

    @Override
    public int getCount(){
        return components.size();
    }

    @Override
    public ListComponents getItem(int position) {
        return components.get(position);
    }

    @Override
    public long getItemId(int position){
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = inflater.inflate(R.layout.component_list, parent, false);
            holder = new ViewHolder(convertView);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        ListComponents component = getItem(position);
        holder.partNumber.setText(component.getPartNumber());
        holder.packageBeside.setText(component.getPackage_Beside());
        holder.description.setText(component.getDescription());
        holder.qty.setText(String.valueOf(component.getQty()));
        return convertView;
    }

    private static final class ViewHolder {
        final TextView partNumber;
        final TextView packageBeside;
        final TextView description;
        final TextView qty;

        ViewHolder(View view) {
            partNumber = view.findViewById(R.id.components_list_partNumber);
            packageBeside = view.findViewById(R.id.components_list_packagebeside);
            description = view.findViewById(R.id.components_list_description);
            qty = view.findViewById(R.id.components_list_qty);
        }
    }
}
