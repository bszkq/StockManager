package com.e.stockmanager.Utils;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.e.stockmanager.R;

import java.io.File;
import java.util.ArrayList;

public class AdapterComponents extends BaseAdapter {
    private final LayoutInflater inflater;
    private final File filesDirectory;
    private final ArrayList<ListComponents> components;

    public AdapterComponents(Context context, ArrayList<ListComponents> components) {
        this.inflater = LayoutInflater.from(context);
        this.filesDirectory = context.getFilesDir();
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
        holder.image.setImageResource(R.drawable.ic_component_placeholder);
        String imagePath = component.getImagePath();
        if (imagePath != null && !imagePath.isEmpty()
                && imagePath.equals(new File(imagePath).getName())) {
            Bitmap bitmap = decodeSampledBitmap(
                    new File(filesDirectory,
                            "component_images/" + imagePath),
                    256, 256);
            if (bitmap != null) {
                holder.image.setImageBitmap(bitmap);
            }
        }
        return convertView;
    }

    private Bitmap decodeSampledBitmap(java.io.File imageFile,
                                       int requestedWidth, int requestedHeight) {
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(imageFile.getAbsolutePath(), bounds);
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
            return null;
        }

        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inSampleSize = calculateSampleSize(
                bounds.outWidth, bounds.outHeight, requestedWidth, requestedHeight);
        return BitmapFactory.decodeFile(imageFile.getAbsolutePath(), options);
    }

    private int calculateSampleSize(int width, int height,
                                    int requestedWidth, int requestedHeight) {
        int sampleSize = 1;
        while (width / sampleSize > requestedWidth
                || height / sampleSize > requestedHeight) {
            sampleSize *= 2;
        }
        return sampleSize;
    }

    private static final class ViewHolder {
        final ImageView image;
        final TextView partNumber;
        final TextView packageBeside;
        final TextView description;
        final TextView qty;

        ViewHolder(View view) {
            image = view.findViewById(R.id.components_list_imagepath);
            partNumber = view.findViewById(R.id.components_list_partNumber);
            packageBeside = view.findViewById(R.id.components_list_packagebeside);
            description = view.findViewById(R.id.components_list_description);
            qty = view.findViewById(R.id.components_list_qty);
        }
    }
}
