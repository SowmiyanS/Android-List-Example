package com.example.pokedex;

import android.view.View;
import android.view.ViewGroup;
import android.view.LayoutInflater;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.util.Log;

import androidx.annotation.NonNull;
import android.content.Intent;
import android.content.Context;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Response;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.Volley;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.JsonArrayRequest;
import org.json.JSONObject;
import org.json.JSONArray;
import org.json.JSONException;

import java.util.List;
import java.util.Arrays;
import java.util.ArrayList;

public class PokedexAdapter extends RecyclerView.Adapter<PokedexAdapter.PokedexViewHolder> {
    public static class PokedexViewHolder extends RecyclerView.ViewHolder {
        private LinearLayout containerView;
        private TextView textView;

        public PokedexViewHolder(View view) {
            super(view);
            this.containerView = view.findViewById(R.id.pokedex_row);
            this.textView = view.findViewById(R.id.pokedex_row_text_view);

            this.containerView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Pokemon current = (Pokemon) containerView.getTag(); // Cast the tag object to pokemon object
                    Intent intent = new Intent(view.getContext(), PokemonActivity.class);
                    intent.putExtra("name", current.getName());
                    intent.putExtra("url", current.getUrl());
                    //intent.putExtra("number", current.getNumber());

                    view.getContext().startActivity(intent);
                }
            });
        }

        public LinearLayout getContainerView() {
            return this.containerView;
        }
        public void setContainerView(LinearLayout containerView) {
            this.containerView = containerView;
        }
        public TextView getTextView() {
            return this.textView;
        }
        public void setTextView(TextView textView) {
            this.textView = textView;
        }
    }

    private List<Pokemon> pokemon = new ArrayList<>(); 
    private RequestQueue requestQueue;

    public PokedexAdapter(Context context) {
        requestQueue = Volley.newRequestQueue(context);
        loadPokemon();
    }

    public void loadPokemon() {
        String url = "https://pokeapi.co/api/v2/pokemon?limit=151";
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null, new Response.Listener<JSONObject>() {
            @Override
            public void onResponse(JSONObject response) {
                try {
                    JSONArray results = response.getJSONArray("results");
                    for(int i = 0;i < results.length();i++) {
                        JSONObject result = results.getJSONObject(i);
                        String name = result.getString("name");

                        pokemon.add(new Pokemon(
                                    name.substring(0, 1).toUpperCase()+name.substring(1),
                                    result.getString("url")
                                    ));
                        Log.i("sowmiyan", result.getString("name"));
                    }
                } catch(JSONException je) {
                    // prnt err
                    Log.e("sowmiyan", "Cannot get the url");
                    je.printStackTrace();
                }
                notifyDataSetChanged();
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                //Log.e("Sowmiyan", "Network error");
            }
        });

        requestQueue.add(request);
    }
    //private List<Pokemon> pokemon = Arrays.asList(
    //        new Pokemon("Bulbasaur", 1),
    //        new Pokemon("Ivysaur", 2),
    //        new Pokemon("Venusaur", 3)
    //        );

    @NonNull
    @Override
    public PokedexViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.pokedex_row_layout, parent, false);
        return new PokedexViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PokedexViewHolder holder, int position) {
        Pokemon current = pokemon.get(position);
        TextView textView = holder.getTextView();
        textView.setText(current.getName());
        LinearLayout containerView = holder.getContainerView();
        containerView.setTag(current);
    }
    @Override
    public int getItemCount() {
        return pokemon.size();
    }
}
