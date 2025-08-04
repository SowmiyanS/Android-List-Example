package com.example.pokedex;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.LinearLayoutManager;
import android.util.Log;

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

public class PokemonActivity extends AppCompatActivity {
    private TextView nameTextView;
    private TextView numberTextView;
    private TextView type1TextView;
    private TextView type2TextView;
    private String url;
    private RequestQueue requestQueue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pokemon); // Make sure activity_pokemon.xml exists
        
        //String name = getIntent().getStringExtra("name");
        url = getIntent().getStringExtra("url");
        requestQueue = new Volley().newRequestQueue(getApplicationContext());
        nameTextView = findViewById(R.id.pokemon_name);
        numberTextView = findViewById(R.id.pokemon_number);
        type1TextView = findViewById(R.id.pokemon_type1);
        type2TextView = findViewById(R.id.pokemon_type2);

        //nameTextView.setText(name);
        //numberTextView.setText(String.format("%03d", number));
        load();
    }

    public void load() {
        //String url = "https://pokeapi.co/api/v2/pokemon";
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null, new Response.Listener<JSONObject>() {
            @Override
            public void onResponse(JSONObject response) {
                try {
                    nameTextView.setText(response.getString("name"));
                    numberTextView.setText(String.format("%03d", response.getInt("id")));
                    JSONArray typeEntries = response.getJSONArray("types");
                    for(int i = 0;i < typeEntries.length();i++) {
                        JSONObject typeEntry = typeEntries.getJSONObject(i);
                        int slot = typeEntry.getInt("slot");
                        String type = typeEntry.getJSONObject("type").getString("name");
                        if(slot == 1) {
                            type1TextView.setText(type);
                        } else if(slot == 2) {
                            type2TextView.setText(type);
                        } else {
                            type2TextView.setText("Else");
                        }
                        Log.i("sowmiyan", type);
                    }
                } catch(JSONException je) {
                    // prnt err
                    Log.e("sowmiyan", "Pokemon json error");
                    je.printStackTrace();
                }
                // notifyDataSetChanged(); Here this method is not available since we are not extending the RecyclerView Adapter
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Log.e("Sowmiyan", "Network error");
            }
        });

        requestQueue.add(request);
    }
}
