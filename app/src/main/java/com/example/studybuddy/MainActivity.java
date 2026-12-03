package com.example.studybuddy;

import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;

import com.example.studybuddy.subject.SubjectDetailActivity;
import com.example.studybuddy.subject.SubjectDetailFragment;
import com.example.studybuddy.subject.SubjectListFragment;

import org.json.JSONException;
import org.json.JSONObject;

public class MainActivity extends AppCompatActivity
        implements SubjectListFragment.OnSubjectSelectedListener {

    private static final String QUOTE_URL = "https://zenquotes.io/api/random";
    private static final String STATE_QUOTE = "state_quote";
    private static final String REQUEST_TAG = "quote_request";

    private boolean twoPane;
    private TextView quoteTextView;
    private String currentQuote = "";
    private RequestQueue requestQueue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        quoteTextView = findViewById(R.id.text_quote);
        Button shareButton = findViewById(R.id.button_share_quote);

        twoPane = findViewById(R.id.detail_container) != null;

        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.list_container, new SubjectListFragment())
                    .commit();
        }

        requestQueue = Volley.newRequestQueue(this);

        if (savedInstanceState != null) {
            currentQuote = savedInstanceState.getString(STATE_QUOTE, "");
        }
        if (currentQuote.isEmpty()) {
            loadQuote();
        } else {
            quoteTextView.setText(currentQuote);
        }

        shareButton.setOnClickListener(v -> shareQuote());
    }

    @Override
    public void onSubjectSelected(long subjectId) {
        if (twoPane) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.detail_container,
                            SubjectDetailFragment.newInstance(subjectId))
                    .commit();
        } else {
            Intent intent = new Intent(this, SubjectDetailActivity.class);
            intent.putExtra(SubjectDetailActivity.EXTRA_SUBJECT_ID, subjectId);
            startActivity(intent);
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_refresh_quote) {
            loadQuote();
            return true;
        } else if (id == R.id.action_settings) {
            startActivity(new Intent(this, SettingsActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private boolean isOnline() {
        ConnectivityManager connMgr =
                (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo networkInfo = connMgr.getActiveNetworkInfo();
        return networkInfo != null && networkInfo.isConnected();
    }

    private void loadQuote() {
        if (!isOnline()) {
            quoteTextView.setText(R.string.no_connection_quote);
            return;
        }

        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, QUOTE_URL, null,
                response -> {
                    try {
                        JSONObject quoteObject = response.getJSONObject(0);
                        currentQuote = "\"" + quoteObject.getString("q") + "\" — "
                                + quoteObject.getString("a");
                        quoteTextView.setText(currentQuote);
                    } catch (JSONException e) {
                        quoteTextView.setText(R.string.quote_error);
                    }
                },
                error -> quoteTextView.setText(R.string.quote_error));

        request.setTag(REQUEST_TAG);
        requestQueue.add(request);
    }

    private void shareQuote() {
        if (currentQuote.isEmpty()) return;

        Intent sendIntent = new Intent();
        sendIntent.setAction(Intent.ACTION_SEND);
        sendIntent.putExtra(Intent.EXTRA_TEXT, currentQuote);
        sendIntent.setType("text/plain"); 

        if (sendIntent.resolveActivity(getPackageManager()) != null) {
            startActivity(sendIntent);
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        outState.putString(STATE_QUOTE, currentQuote);
        super.onSaveInstanceState(outState);
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (requestQueue != null) {
            requestQueue.cancelAll(REQUEST_TAG);
        }
    }
}