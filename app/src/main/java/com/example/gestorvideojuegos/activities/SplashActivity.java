package com.example.gestorvideojuegos.activities;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.gestorvideojuegos.R;
import com.example.gestorvideojuegos.utils.LocaleHelper;
import com.example.gestorvideojuegos.utils.NotificationHelper;

public class SplashActivity extends AppCompatActivity {

    private static final int SPLASH_DURATION = 1800;

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(LocaleHelper.wrap(newBase));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        NotificationHelper.createNotificationChannel(this);

        // Animate splash elements
        animateSplash();

        new Handler().postDelayed(() -> {
            startActivity(new Intent(SplashActivity.this, MainActivity.class));
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
            finish();
        }, SPLASH_DURATION);
    }

    private void animateSplash() {
        ImageView icon = findViewById(R.id.ivSplashIcon);
        TextView title = findViewById(R.id.tvSplashTitle);
        TextView subtitle = findViewById(R.id.tvSplashSubtitle);

        Animation iconAnim = AnimationUtils.loadAnimation(this, R.anim.splash_icon);
        Animation titleAnim = AnimationUtils.loadAnimation(this, R.anim.splash_title);
        Animation subtitleAnim = AnimationUtils.loadAnimation(this, R.anim.splash_subtitle);

        icon.startAnimation(iconAnim);
        title.startAnimation(titleAnim);
        subtitle.startAnimation(subtitleAnim);
    }
}
