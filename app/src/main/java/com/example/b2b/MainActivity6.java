package com.example.b2b;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.content.Intent;
import android.net.Uri;
import java.util.ArrayList;
import java.util.List;

public class MainActivity6 extends AppCompatActivity {

    // RecyclerView
    private RecyclerView devRecyclerView;
    private EditText searchDev;
    private DeveloperAdapter adapter;

    // Role Selection
    private CardView roleClient, roleDeveloper;
    private View clientIndicator, developerIndicator;

    // Selected Developer Card
    private CardView selectedDevCard;
    private TextView selectedDevName;
    private TextView selectedDevSkills;
    private TextView selectedDevRate;
    private TextView selectedDevDescription;
    private TextView selectedDevAvatarText;
    private TextView selectedDevGithubLink;  // <-- DECLARED HERE
    private CardView selectedDevAvatar;

    // Buttons
    private Button btnOpenDealRoom;

    // Navigation
    private LinearLayout navAuth, navAIHub, navRegistry, navDealRoom;
    private CardView backBtn;

    // State
    private Developer selectedDeveloper = null;
    private boolean isClient = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main6);

        initViews();
        setupRecyclerView();
        setupRoleSelection();
        setupSearch();
        setupNavigation();
        setupDealRoomButton();
        setupSelectedDeveloperClicks();

        backBtn.setOnClickListener(v -> finish());
    }

    private void initViews() {
        // RecyclerView
        devRecyclerView = findViewById(R.id.devRecyclerView);
        searchDev = findViewById(R.id.searchDev);

        // Role Selection
        roleClient = findViewById(R.id.roleClient);
        roleDeveloper = findViewById(R.id.roleDeveloper);
        clientIndicator = findViewById(R.id.clientIndicator);
        developerIndicator = findViewById(R.id.developerIndicator);

        // Selected Developer Card
        selectedDevCard = findViewById(R.id.selectedDevCard);
        selectedDevName = findViewById(R.id.selectedDevName);
        selectedDevSkills = findViewById(R.id.selectedDevSkills);
        selectedDevRate = findViewById(R.id.selectedDevRate);
        selectedDevDescription = findViewById(R.id.selectedDevDescription);
        selectedDevAvatarText = findViewById(R.id.selectedDevAvatarText);
        selectedDevAvatar = findViewById(R.id.selectedDevAvatar);
        selectedDevGithubLink = findViewById(R.id.selectedDevGithubLink);  // <-- INITIALIZED HERE

        // Buttons
        btnOpenDealRoom = findViewById(R.id.btnOpenDealRoom);

        // Navigation
        navAuth = findViewById(R.id.navAuth);
        navAIHub = findViewById(R.id.navAIHub);
        navRegistry = findViewById(R.id.navRegistry);
        navDealRoom = findViewById(R.id.navDealRoom);
        backBtn = findViewById(R.id.backBtn);
    }

    private void setupRecyclerView() {
        devRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new DeveloperAdapter(getSampleDevelopers(), developer -> {
            selectedDeveloper = developer;
            selectedDevCard.setVisibility(View.VISIBLE);

            // Set developer info
            selectedDevName.setText(developer.getName());
            selectedDevSkills.setText(developer.getSkills());
            selectedDevRate.setText(developer.getRate());
            selectedDevDescription.setText(developer.getDescription());

            // Set avatar initials
            String initials = getInitials(developer.getName());
            selectedDevAvatarText.setText(initials);

            // Set GitHub link
            if (developer.getGithub() != null && !developer.getGithub().isEmpty()) {
                selectedDevGithubLink.setVisibility(View.VISIBLE);
                selectedDevGithubLink.setText("🐙 GitHub");
                selectedDevGithubLink.setOnClickListener(v -> {
                    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(developer.getGithub()));
                    startActivity(intent);
                });
            } else {
                selectedDevGithubLink.setVisibility(View.GONE);
            }

            if (!isClient) {
                Toast.makeText(this, "Switch to 'Client' role to hire", Toast.LENGTH_SHORT).show();
            }
        });
        devRecyclerView.setAdapter(adapter);
    }

    private void setupSelectedDeveloperClicks() {
        // Name click - opens GitHub
        selectedDevName.setOnClickListener(v -> {
            if (selectedDeveloper != null && selectedDeveloper.getGithub() != null) {
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(selectedDeveloper.getGithub()));
                startActivity(intent);
            } else {
                Toast.makeText(this, "No GitHub profile available", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private String getInitials(String name) {
        String[] parts = name.split(" ");
        if (parts.length >= 2) {
            return String.valueOf(parts[0].charAt(0)) + String.valueOf(parts[1].charAt(0));
        } else if (parts.length == 1) {
            return String.valueOf(parts[0].charAt(0));
        }
        return "?";
    }

    private void setupRoleSelection() {
        roleClient.setOnClickListener(v -> {
            isClient = true;
            clientIndicator.setBackgroundColor(getResources().getColor(android.R.color.holo_blue_dark));
            developerIndicator.setBackgroundColor(getResources().getColor(android.R.color.darker_gray));
            Toast.makeText(this, "Client mode: Select a developer to hire", Toast.LENGTH_SHORT).show();
        });

        roleDeveloper.setOnClickListener(v -> {
            isClient = false;
            developerIndicator.setBackgroundColor(getResources().getColor(android.R.color.holo_blue_dark));
            clientIndicator.setBackgroundColor(getResources().getColor(android.R.color.darker_gray));
            selectedDevCard.setVisibility(View.GONE);
            Toast.makeText(this, "Developer mode: Browse available projects", Toast.LENGTH_SHORT).show();
        });
    }

    private void setupSearch() {
        searchDev.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                adapter.filter(s.toString());
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {}
        });
    }

    private void setupDealRoomButton() {
        btnOpenDealRoom.setOnClickListener(v -> {
            if (selectedDeveloper != null && isClient) {
                Intent intent = new Intent(MainActivity6.this, MainActivity4.class);
                intent.putExtra("developer_name", selectedDeveloper.getName());
                intent.putExtra("developer_skills", selectedDeveloper.getSkills());
                intent.putExtra("developer_rate", selectedDeveloper.getRate());
                intent.putExtra("developer_id", selectedDeveloper.getId());
                intent.putExtra("developer_github", selectedDeveloper.getGithub());
                intent.putExtra("developer_description", selectedDeveloper.getDescription());
                startActivity(intent);
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            } else if (!isClient) {
                Toast.makeText(this, "Please select 'I'm a Client' role to hire developers", Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(this, "Please select a developer first", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupNavigation() {
        navAuth.setOnClickListener(v -> finish());

        navAIHub.setOnClickListener(v -> {
            Toast.makeText(this, "AI Hub coming soon", Toast.LENGTH_SHORT).show();
        });

        navRegistry.setOnClickListener(v -> {
            Toast.makeText(this, "Already on Registry", Toast.LENGTH_SHORT).show();
        });

        navDealRoom.setOnClickListener(v -> {
            if (selectedDeveloper != null && isClient) {
                btnOpenDealRoom.performClick();
            } else {
                Toast.makeText(this, "Select a developer first (Client mode)", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private List<Developer> getSampleDevelopers() {
        List<Developer> developers = new ArrayList<>();
        developers.add(new Developer(
                "1",
                "Priya Sharma",
                "Full-Stack | React, Node, AWS",
                "$85/hr",
                "https://github.com/priyasharma",
                "Full-stack developer with 5+ years experience in React, Node.js, and AWS",
                4.9,
                true
        ));
        developers.add(new Developer(
                "2",
                "Amit Kumar",
                "Mobile | Flutter, Kotlin, Swift",
                "$75/hr",
                "https://github.com/amitkumar",
                "Mobile app specialist with expertise in Flutter, Kotlin, and Swift",
                4.7,
                true
        ));
        developers.add(new Developer(
                "3",
                "Sneha Patel",
                "AI/ML | Python, TensorFlow, GCP",
                "$95/hr",
                "https://github.com/snehapatel",
                "AI/ML engineer with deep learning and computer vision expertise",
                5.0,
                true
        ));
        developers.add(new Developer(
                "4",
                "Rahul Singh",
                "Blockchain | Solidity, Rust, Web3",
                "$110/hr",
                "https://github.com/rahulsingh",
                "Blockchain developer specializing in DeFi and smart contracts",
                4.8,
                true
        ));
        developers.add(new Developer(
                "5",
                "Neha Jain",
                "DevOps | Kubernetes, Terraform, Azure",
                "$90/hr",
                "https://github.com/nehajain",
                "DevOps engineer with expertise in cloud infrastructure and CI/CD",
                4.6,
                false
        ));
        developers.add(new Developer(
                "6",
                "Vikram Rao",
                "Backend | Go, PostgreSQL, Redis",
                "$80/hr",
                "https://github.com/vikramrao",
                "Backend developer specializing in high-performance Go services",
                4.5,
                true
        ));
        developers.add(new Developer(
                "7",
                "Ananya Reddy",
                "Frontend | Vue, Angular, Svelte",
                "$70/hr",
                "https://github.com/ananyareddy",
                "Frontend expert with modern framework experience",
                4.8,
                false
        ));
        return developers;
    }
}