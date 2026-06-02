package com.example.mymroject;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import android.view.MotionEvent;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import android.widget.AutoCompleteTextView;
import android.widget.ArrayAdapter;

import java.util.ArrayList;
import java.util.List;

public class AdminActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private PlaceAdapter adapter;
    private List<TouristPlace> placesList = new ArrayList<>();

    // Temporary storage for selected images
    private Uri selectedSmallIconUri;
    private Uri selectedLargeImageUri;
    private DatabaseHelper dbHelper;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        // Request permissions
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.READ_MEDIA_IMAGES}, 2001);
            }
        } else {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, 2002);
            }
        }

        recyclerView = findViewById(R.id.recyclerPlaces);
        FloatingActionButton fabAdd = findViewById(R.id.fabAdd);
        FloatingActionButton fabBackToLogin = findViewById(R.id.fabBackToLogin);





        dbHelper = new DatabaseHelper(this);
        dbHelper.getWritableDatabase();

        loadPlaces();
        setupRecyclerView();

        makeFabDraggable(fabAdd, () -> showAddEditDialog(null));

        makeFabDraggable(fabBackToLogin, () -> {
            Intent intent = new Intent(AdminActivity.this, LoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });
    }

    // Make FAB draggable
    private void makeFabDraggable(FloatingActionButton fab, Runnable onClickAction) {
        final float[] initialTouchX = new float[1];
        final float[] initialTouchY = new float[1];
        final boolean[] isDragging = {false};
        final long[] touchStartTime = new long[1];

        fab.setOnTouchListener((v, event) -> {
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    initialTouchX[0] = event.getRawX() - v.getX();
                    initialTouchY[0] = event.getRawY() - v.getY();
                    isDragging[0] = false;
                    touchStartTime[0] = System.currentTimeMillis();
                    return true;

                case MotionEvent.ACTION_MOVE:
                    float newX = event.getRawX() - initialTouchX[0];
                    float newY = event.getRawY() - initialTouchY[0];

                    newX = Math.max(0, Math.min(newX, getResources().getDisplayMetrics().widthPixels - v.getWidth()));
                    newY = Math.max(0, Math.min(newY, getResources().getDisplayMetrics().heightPixels - v.getHeight()));

                    v.setX(newX);
                    v.setY(newY);
                    isDragging[0] = true;
                    return true;

                case MotionEvent.ACTION_UP:
                    if (!isDragging[0] && (System.currentTimeMillis() - touchStartTime[0] < 300)) {
                        onClickAction.run();
                    }
                    return true;
            }
            return false;
        });
    }

    /**
     * Load places from SQLite
     */
    private void loadPlaces() {
        placesList.clear();
        placesList.addAll(dbHelper.getAllPlaces());

        if (placesList.isEmpty()) {
            prepareDefaultPlaces();
        }
    }


    /**
     * Insert default places into SQLite (only first time)
     */
    private void prepareDefaultPlaces() {
        placesList.clear();

        // Cultural Sites
        placesList.add(new TouristPlace("Nizwa Fort", "Cultural Sites", 22.9332, 57.5302,
                "The largest fort in Oman and one of the most famous historical landmarks. "
                        + "Built in the 17th century by Imam Sultan bin Saif Al Ya’rubi, it served as a political and military stronghold. "
                        + "The fort is renowned for its massive circular tower, defensive architecture, and underground chambers. "
                        + "It also contains exhibits of traditional weaponry, manuscripts, and Omani heritage, making it a cultural hub.",
                String.valueOf(R.drawable.castle),
                String.valueOf(R.drawable.nizwafort),"Al Dakhiliyah"));

        placesList.add(new TouristPlace("Jabrin Castle", "Cultural Sites", 22.9153, 57.2493,
                "Constructed in 1670, Jabrin Castle is celebrated for its beautiful decorations and Islamic architecture. "
                        + "It was originally built as a palace and later became a center for learning, especially Islamic law, astronomy, and medicine. "
                        + "The castle features intricately painted ceilings, carved wooden doors, and hidden passages. "
                        + "Visitors can explore its classrooms, prayer halls, and royal chambers.",
                String.valueOf(R.drawable.castle),
                String.valueOf(R.drawable.jabrincastle),"Al Dakhiliyah"));

        placesList.add(new TouristPlace("Sultan Qaboos Grand Mosque", "Cultural Sites", 23.5838, 58.3887,
                "One of the largest mosques in the region, accommodating over 20,000 worshippers. "
                        + "It is famous for its stunning Persian carpet, which is one of the largest hand-woven carpets in the world, "
                        + "and its grand chandelier adorned with Swarovski crystals. "
                        + "The mosque combines modern Islamic architecture with traditional Omani design, "
                        + "and it is open to visitors of all faiths to promote cultural understanding.",
                String.valueOf(R.drawable.castle),
                String.valueOf (R.drawable.sultanqaboos),"Muscat"));

        placesList.add(new TouristPlace("Bait Al Marah Fort", "Cultural Sites", 23.5836, 56.5401,
                "A historic fort dating back to the 17th century, strategically built to protect trade routes. "
                        + "It showcases traditional Omani defensive architecture with watchtowers and thick walls. "
                        + "The fort also reflects the lifestyle of Omani rulers, with living quarters, storage rooms, and weapon displays. "
                        + "It remains a symbol of resilience and heritage in the region.",
                String.valueOf (R.drawable.castle),
                String.valueOf (R.drawable.baitalmarah),"Al Dhahirah"));

        placesList.add(new TouristPlace("Sumhuram Archaeological Park", "Cultural Sites", 17.0190, 54.4500,
                "Sumhuram Archaeological Park contains the ruins of an ancient port city linked to the frankincense trade. "
                        + "It offers insight into Oman’s rich history and was once a thriving hub for merchants and sailors. "
                        + "Visitors can explore stone walls, gates, and temples, while learning about the UNESCO-listed Land of Frankincense. "
                        + "The site also provides panoramic views of Khor Rori lagoon, combining archaeology with natural beauty. "
                        + "It is one of the most important archaeological sites in Dhofar, attracting historians, tourists, and researchers alike.",
                String.valueOf(R.drawable.castle),
                String.valueOf(R.drawable.sumharam), "Dhofar"
        ));

        placesList.add(new TouristPlace("Taqah Castle", "Cultural Sites", 17.0450, 54.4000,
                "Taqah Castle is a historic fort built in the 19th century, showcasing traditional Omani architecture. "
                        + "It served as a residence for local rulers and now functions as a museum displaying artifacts, weaponry, and household items. "
                        + "Visitors can explore its towers, courtyards, and exhibition halls, gaining insight into Dhofar’s heritage and lifestyle. "
                        + "The castle is located in the town of Taqah, offering easy access for cultural tours. "
                        + "It is especially popular during Khareef season when the surrounding landscapes turn green, adding natural beauty to the cultural experience.",
                String.valueOf(R.drawable.castle),
                String.valueOf(R.drawable.taqahcastle), "Dhofar"
        ));
        placesList.add(new TouristPlace("Al Ayjah Lighthouse - Sur", "Cultural Sites", 22.5660, 59.5280,
                "Al Ayjah Lighthouse is a historic landmark in Sur, built to guide ships along Oman’s coast. "
                        + "It offers panoramic views of Sur’s old town, dhow shipyards, and the Arabian Sea. "
                        + "Visitors can explore the surrounding traditional neighborhoods and learn about Sur’s maritime heritage. "
                        + "The lighthouse is also a popular spot for photography, especially at sunset when the sea and town glow with golden light.",
                String.valueOf(R.drawable.castle),
                String.valueOf(R.drawable.alayjah), "South Sharqiyah"
        ));
        placesList.add(new TouristPlace("Jabal Al-Hawra (Yanqul State)", "Cultural Sites", 23.6000, 56.8000,
                "Jabal Al-Hawra in Yanqul is a historic mountain site known for its ancient settlements. "
                        + "It reflects Oman’s heritage with ruins, old pathways, and traditional stone houses. "
                        + "The site is believed to have been a strategic lookout point in ancient times, offering views across valleys and trade routes. "
                        + "Visitors can explore the mountain trails, discover remnants of old villages, and learn about the history of Yanqul through oral traditions preserved by locals.",
                String.valueOf(R.drawable.castle),
                String.valueOf(R.drawable.hawra),"Al Dhahirah"
        ));

        placesList.add(new TouristPlace("Mount Al-Khatim and its ruins (Yanqul State)", "Cultural Sites", 23.6500, 56.8500,
                "Mount Al-Khatim in Yanqul is home to ancient ruins and archaeological remains. "
                        + "It showcases Oman’s early civilization with stone structures and defensive walls. "
                        + "The ruins include watchtowers and foundations of old settlements, highlighting the area’s strategic importance. "
                        + "Visitors can hike to the ruins, enjoy panoramic views of the surrounding valleys, and study the architectural techniques used by early Omani builders.",
                String.valueOf(R.drawable.castle),
                String.valueOf(R.drawable.khatim),"Al Dhahirah"
        ));

        placesList.add(new TouristPlace("Al-Waqbah village (Yanqul province)", "Cultural Sites", 23.6200, 56.8200,
                "Al-Waqbah is a traditional village in Yanqul province, known for its old houses, falaj irrigation system, and cultural heritage. "
                        + "The village preserves authentic Omani rural life, with mud-brick houses and narrow alleys. "
                        + "Visitors can walk through the village, see traditional farming practices, and experience the falaj system that has sustained agriculture for centuries. "
                        + "The site offers a glimpse into Oman’s living heritage and community traditions.",
                String.valueOf(R.drawable.castle),
                String.valueOf(R.drawable.waqbah),"Al Dhahirah"
        ));

        placesList.add(new TouristPlace("Al-Salif Fort", "Cultural Sites", 23.7500, 56.9000,
                "Al-Salif Fort is a historic defensive structure built to protect trade routes. "
                        + "It features watchtowers, thick walls, and traditional Omani architecture. "
                        + "The fort played a vital role in safeguarding caravans and merchants passing through the region. "
                        + "Visitors can explore its courtyards, climb its towers, and learn about its role in regional defense and governance.",
                String.valueOf(R.drawable.castle),
                String.valueOf(R.drawable.saliif),"Al Dhahirah"
        ));

        placesList.add(new TouristPlace("Al-Aynayn Castle", "Cultural Sites", 23.7700, 56.9500,
                "Al-Aynayn Castle is a cultural landmark in Yanqul, showcasing Omani fortification style. "
                        + "It served as a residence for local rulers and now stands as a heritage site. "
                        + "The castle includes living quarters, storage rooms, and defensive towers. "
                        + "Visitors can explore its gates, exhibition halls, and learn about the daily life of rulers and soldiers who once lived there.",
                String.valueOf(R.drawable.castle),
                String.valueOf(R.drawable.aynayn),"Al Dhahirah"
        ));

        placesList.add(new TouristPlace("Bat Archaeological Site", "Cultural Sites", 23.2500, 56.7500,
                "The Bat Archaeological Site is a UNESCO World Heritage Site in Oman. "
                        + "It is famous for its Bronze Age tombs, stone towers, and ancient settlements dating back over 4,000 years. "
                        + "The site is part of the Land of Frankincense and highlights Oman’s prehistoric civilization. "
                        + "Visitors can explore the ruins, learn about burial practices, and study the unique beehive-shaped tombs that make Bat globally significant.",
                String.valueOf(R.drawable.castle),
                String.valueOf(R.drawable.bat),"Al Dhahirah"
        ));
        placesList.add(new TouristPlace("Khasab Fort", "Cultural Sites", 26.2000, 56.2500,
                "Khasab Fort in Musandam was built by the Portuguese in the 17th century and later renovated by Omanis. "
                        + "It houses exhibits of traditional boats, weapons, and regional heritage. "
                        + "Visitors can explore its towers, museum halls, and learn about Musandam’s history.",
                String.valueOf(R.drawable.castle), String.valueOf(R.drawable.khasabfort), "Musandam"));

        placesList.add(new TouristPlace("Al-Khandaq Fort", "Cultural Sites", 24.2500, 55.8000,
                "Al-Khandaq Fort in Al-Buraimi is a historic defensive structure surrounded by a moat. "
                        + "It reflects traditional Omani military architecture and played a key role in protecting trade routes. "
                        + "Visitors can explore its thick walls, watchtowers, and learn about Al-Buraimi’s heritage.",
                String.valueOf(R.drawable.castle), String.valueOf(R.drawable.khandaqfort), "Al Buraimi"));

        placesList.add(new TouristPlace("Hafit Tombs", "Cultural Sites", 24.2000, 55.8000,
                "The Hafit Tombs near Al-Buraimi are part of Oman’s UNESCO World Heritage sites. "
                        + "Dating back over 5,000 years, they showcase Bronze Age burial practices. "
                        + "Visitors can hike the area, explore ancient stone tombs, and enjoy views of Jebel Hafit.",
                String.valueOf(R.drawable.castle), String.valueOf(R.drawable.hafittombs), "Al Buraimi"));

        placesList.add(new TouristPlace("Falaj Al-Sa'arani", "Cultural Sites", 24.2500, 55.8000,
                "Falaj Al-Sa'arani in Al-Buraimi is a traditional irrigation system that has sustained agriculture for centuries. "
                        + "It highlights Oman’s ingenuity in water management. "
                        + "Visitors can walk along the falaj channels and see how local farms still depend on this heritage system.",
                String.valueOf(R.drawable.castle),String.valueOf(R.drawable.falaj), "Al Buraimi"));

        placesList.add(new TouristPlace("Harat Hamasa", "Cultural Sites", 24.2500, 55.8000,
                "Harat Hamasa in Al-Buraimi is a historic neighborhood with traditional mud-brick houses and narrow alleys. "
                        + "It reflects authentic Omani architecture and lifestyle. "
                        + "Visitors can explore old homes, mosques, and markets, experiencing the living heritage of the region.",
                String.valueOf(R.drawable.castle),String.valueOf(R.drawable.hamasa), "Al Buraimi"));

        placesList.add(new TouristPlace("Sohar Fort", "Cultural Sites", 24.3400, 56.7300,
                "Sohar Fort is one of Oman’s most important historical landmarks. "
                        + "Built in the 13th century, it served as a defensive stronghold and administrative center. "
                        + "Visitors can explore its museum, towers, and learn about Sohar’s role in maritime trade.",
                String.valueOf(R.drawable.castle), String.valueOf(R.drawable.soharfort), "North Batinah"));

        placesList.add(new TouristPlace("Saham Fort", "Cultural Sites", 24.1700, 56.8900,
                "Saham Fort in North Batinah is a coastal fort overlooking the sea. "
                        + "It showcases traditional Omani defensive architecture and offers views of fishing villages. "
                        + "Visitors can explore its towers, courtyards, and learn about Saham’s history.",
                String.valueOf(R.drawable.castle),String.valueOf(R.drawable.sahamfort), "North Batinah"));



// Natural Sites
        placesList.add(new TouristPlace("Jebel Akhdar", "Natural Sites", 23.1329, 57.6276,
                "Known as the Green Mountain, Jebel Akhdar is famous for its terraced farms, rose plantations, and cool climate. "
                        + "It is part of the Al Hajar mountain range and offers breathtaking hiking trails. "
                        + "The area is also known for pomegranate and apricot orchards, and traditional rose water production. "
                        + "Visitors enjoy panoramic views, eco-tourism, and cultural villages. "
                        + "Entry: Paid (4WD permit) - 5 OMR per vehicle. Opening hours: 6:00 AM - 6:00 PM (Daily).",
                String.valueOf(R.drawable.natural1),
                String.valueOf(R.drawable.jebelakhdar),"Al Dakhiliyah"));

        placesList.add(new TouristPlace("Wadi Shab", "Natural Sites", 22.8389, 59.2469,
                "A spectacular valley famous for waterfalls, turquoise pools, and hidden caves. "
                        + "It is one of Oman’s most popular trekking destinations, combining natural beauty with adventure. "
                        + "Visitors can swim in freshwater pools, explore caves with waterfalls inside, and enjoy lush greenery. "
                        + "The wadi is also home to traditional farming communities. "
                        + "Entry: Free. Opening hours: Open 24 hours (Best visited during daylight).",
                String.valueOf(R.drawable.natural1),
                String.valueOf(R.drawable.wadishab),"North Sharqiyah"));

        placesList.add(new TouristPlace("Wadi Bani Khalid", "Natural Sites", 22.6196, 59.0935,
                "One of the most beautiful valleys in Oman’s Eastern Region. "
                        + "It is famous for its crystal-clear pools surrounded by palm trees and dramatic rock formations. "
                        + "The wadi is a popular picnic spot, offering swimming areas and shaded resting places. "
                        + "Nearby caves add to the adventure for explorers. "
                        + "Entry: Free. Opening hours: Open 24 hours (Best visited 7:00 AM - 6:00 PM).",
                String.valueOf(R.drawable.natural1),
                String.valueOf(R.drawable.wadikhalid),"North Sharqiyah"));

        placesList.add(new TouristPlace("Bimmah Sinkhole", "Natural Sites", 23.0362, 59.0718,
                "A stunning natural sinkhole formed by limestone collapse, filled with turquoise water. "
                        + "Local legends suggest it was created by a meteor strike, giving it cultural significance. "
                        + "It is a popular swimming destination and part of the Hawiyat Najm Park. "
                        + "The site combines geological wonder with folklore. "
                        + "Entry: Free. Opening hours: 8:00 AM - 8:00 PM (Daily).",
                String.valueOf(R.drawable.natural1),
                String.valueOf(R.drawable.bimmah),"South Sharqiyah"));

        placesList.add(new TouristPlace("Arabian Oryx Sanctuary", "Natural Sites", 20.5850, 56.0920,
                "The Arabian Oryx Sanctuary is a UNESCO-recognized reserve located in central Oman. "
                        + "It is home to the Arabian Oryx, gazelles, and other desert wildlife that thrive in the arid environment. "
                        + "The sanctuary plays a vital role in conservation, protecting endangered species and restoring populations once thought extinct. "
                        + "Visitors can join guided tours to learn about Omani efforts in wildlife preservation, explore desert landscapes, and observe animals in their natural habitat. "
                        + "The area also showcases traditional Bedouin culture and offers opportunities for eco-tourism. "
                        + "Entry: Paid (Guided tour). Opening hours: 7:00 AM - 5:00 PM.",
                String.valueOf(R.drawable.natural1),
                String.valueOf(R.drawable.arabian),"Al Wusta"));

        placesList.add(new TouristPlace("Sugar Dunes - Al Khaluf", "Natural Sites", 20.5000, 57.2500,
                "The Sugar Dunes of Al Khaluf are famous for their dazzling white sand dunes stretching along the Arabian Sea. "
                        + "This unique destination combines desert and coastal scenery, creating a surreal landscape perfect for camping and photography. "
                        + "The dunes are popular for sand-boarding, off-road driving, and stargazing at night under clear skies. "
                        + "Visitors can enjoy the contrast of turquoise waters meeting pristine dunes, making it one of Oman’s hidden gems. "
                        + "The area is remote and peaceful, ideal for adventure seekers and nature lovers. "
                        + "Entry: Free. Opening hours: Open 24 hours.",
                String.valueOf(R.drawable.natural1),
                String.valueOf(R.drawable.sugar),"Al Wusta"));

        placesList.add(new TouristPlace("Rock Garden of Duqm", "Natural Sites", 19.7000, 57.7000,
                "The Rock Garden of Duqm is a natural open-air museum featuring bizarre limestone and sandstone formations. "
                        + "Shaped by wind and water over millions of years, the rocks resemble sculptures and abstract art. "
                        + "It is a geological wonder that attracts scientists, photographers, and tourists alike. "
                        + "Visitors can walk among the formations, explore the desert surroundings, and learn about Oman’s geological history. "
                        + "The site is especially beautiful at sunrise and sunset when the rocks glow in golden hues, offering a magical experience. "
                        + "Entry: Free. Opening hours: Open 24 hours.",
                String.valueOf(R.drawable.natural1),
                String.valueOf(R.drawable.rock),"Al Wusta"));

        placesList.add(new TouristPlace("Wadi Darbat", "Natural Sites", 17.1500, 54.4500,
                "Wadi Darbat in Salalah is a lush valley famous for its seasonal waterfalls, flowing rivers, and green landscapes during the Khareef season. "
                        + "Visitors can enjoy boat rides on the lake, picnics under the shade of trees, and hikes through scenic trails. "
                        + "The valley is home to camels, cattle, and migratory birds, making it a unique blend of nature and culture. "
                        + "Nearby caves and mountains add adventure opportunities, while the cool climate makes it a perfect escape in summer. "
                        + "Entry: Free. Opening hours: Open 24 hours (Best during Khareef season).",
                String.valueOf(R.drawable.natural1),
                String.valueOf(R.drawable.wadidarbat), "Dhofar"));

        placesList.add(new TouristPlace("Ayn Razat", "Natural Sites", 17.1000, 54.2000,
                "Ayn Razat is a natural spring and garden located near Salalah. "
                        + "It is famous for its flowing water, lush greenery, and landscaped gardens. "
                        + "Visitors can enjoy walking paths, shaded areas, and picnic spots surrounded by mountains. "
                        + "The site is especially popular during Khareef when the gardens bloom with vibrant colors, offering a peaceful retreat. "
                        + "Entry: Free. Opening hours: 8:00 AM - 8:00 PM (Daily).",
                String.valueOf(R.drawable.natural1),
                String.valueOf(R.drawable.aynrazat),"Dhofar"));

        placesList.add(new TouristPlace("Wetland Reserve", "Natural Sites", 21.5000, 58.5000,
                "The Wetland Reserve in Al Wusta is one of Oman’s most important ecological areas, recognized under the Ramsar Convention. "
                        + "It covers vast lagoons, mangrove forests, and salt flats that serve as a sanctuary for migratory birds. "
                        + "Over 500,000 birds visit annually, including flamingos, herons, and rare species such as the osprey. "
                        + "The reserve also supports marine life like turtles, dolphins, and fish nurseries. "
                        + "Visitors can join eco-tours, enjoy birdwatching platforms, and explore educational trails highlighting Oman’s conservation efforts. "
                        + "Entry: Free. Opening hours: 7:00 AM - 5:00 PM.",
                String.valueOf(R.drawable.natural1),
                String.valueOf(R.drawable.wetland),"Al Wusta"));

        placesList.add(new TouristPlace("Pink Lakes", "Natural Sites", 20.8000, 57.9000,
                "The Pink Lakes are seasonal saltwater lagoons located along Oman’s coast, especially near Al Wusta and Al Sharqiyah. "
                        + "Their striking pink color is caused by high salinity and the presence of algae such as Dunaliella salina. "
                        + "These lakes are a rare geological phenomenon, attracting scientists, photographers, and tourists. "
                        + "Visitors can enjoy breathtaking views, learn about the unique ecosystem, and witness migratory birds feeding in the area. "
                        + "The lakes are best visited during cooler months when the colors are most vibrant. "
                        + "Entry: Free. Opening hours: Open 24 hours.",
                String.valueOf(R.drawable.natural1),
                String.valueOf(R.drawable.pinklakes),"Al Wusta"));

        placesList.add(new TouristPlace("Haima Desert Sands", "Natural Sites", 19.9500, 56.2500,
                "Haima Desert Sands in Al Wusta are vast golden dunes stretching endlessly across the horizon. "
                        + "The area is known for its Bedouin heritage, camel caravans, and traditional desert life. "
                        + "Visitors can experience desert camping, camel rides, and stargazing under crystal-clear skies. "
                        + "The sands are also home to unique desert wildlife such as gazelles and foxes. "
                        + "Adventure seekers can enjoy off-road driving and photography of the dramatic landscapes. "
                        + "Entry: Free. Opening hours: Open 24 hours.",
                String.valueOf(R.drawable.natural1),
                String.valueOf(R.drawable.haima),"Al Wusta"));

        placesList.add(new TouristPlace("Empty Quarter Sands", "Natural Sites", 18.5000, 55.0000,
                "The Empty Quarter (Rub’ al Khali) is the largest continuous sand desert in the world, covering parts of Oman, Saudi Arabia, and the UAE. "
                        + "It is famous for its towering dunes, some reaching heights of over 250 meters, and its endless horizons. "
                        + "The desert holds historical significance as ancient trade routes once crossed its vast expanse. "
                        + "Visitors can join guided desert expeditions, enjoy off-road driving, and witness breathtaking sunsets over the dunes. "
                        + "It is a destination for explorers seeking solitude, adventure, and the raw beauty of untouched desert landscapes. "
                        + "Entry: Free (Guided tours recommended). Opening hours: Open 24 hours.",
                String.valueOf(R.drawable.natural1),
                String.valueOf(R.drawable.emptyquarter),"Dhofar"));


// Beach Sites
        placesList.add(new TouristPlace("Mutrah Corniche", "Beach Sites", 23.6204, 58.5663,
                "The most famous waterfront in Muscat, stretching along the harbor with views of traditional dhows and mountains. "
                        + "It is lined with cafes, souqs, and historic buildings. "
                        + "Visitors can enjoy sunset walks, seafood restaurants, and the vibrant Mutrah Souq nearby. "
                        + "The Corniche is a blend of modern leisure and traditional culture. "
                        + "Entry: Free. Open 24 hours.",
                String.valueOf(R.drawable.ship),
                String.valueOf(R.drawable.mutrahcorniche), "Muscat"));

        placesList.add(new TouristPlace("Musandam Fjords", "Beach Sites", 26.0695, 56.3062,
                "Known as the Norway of Arabia, the Musandam Fjords are famous for dramatic cliffs and crystal-clear waters. "
                        + "Visitors can enjoy dhow cruises, dolphin watching, snorkeling, and diving. "
                        + "The fjords are rich in marine biodiversity and offer breathtaking scenery. "
                        + "It is a top destination for eco-tourism and adventure seekers. "
                        + "Entry: Paid (Dhow tour) - 15-25 OMR per person. Opening hours: Tours from 8:00 AM - 5:00 PM.",
                String.valueOf(R.drawable.ship),
                String.valueOf(R.drawable.musandamfjords),"Musandam"));

        placesList.add(new TouristPlace("Daymaniyat Islands", "Beach Sites", 23.8556, 58.0881,
                "A UNESCO-protected marine nature reserve. "
                        + "The islands are home to coral reefs, nesting turtles, and diverse marine life. "
                        + "They are popular for snorkeling, diving, and eco-tourism. "
                        + "The reserve plays a vital role in marine conservation in Oman. "
                        + "Entry: Paid (Boat trip) - 20-30 OMR per person. Opening hours: Day trips 8:00 AM - 4:00 PM.",
                String.valueOf(R.drawable.ship),
                String.valueOf(R.drawable.daymaniyat1),"South Batinah"));

        placesList.add(new TouristPlace("Al Mughsail Beach", "Beach Sites", 16.9390, 53.7740,
                "Al Mughsail Beach in Salalah is one of Oman’s most iconic coastal destinations. "
                        + "It is famous for its dramatic blowholes that shoot seawater high into the air, especially during the Khareef (monsoon) season. "
                        + "The beach stretches for several kilometers with soft white sand and turquoise waters, surrounded by towering limestone cliffs. "
                        + "Nearby, Marneef Cave offers shaded viewpoints overlooking the Arabian Sea. "
                        + "Visitors can enjoy walking along the corniche, picnicking, photography, and watching the powerful waves crash against the rocks. "
                        + "The area is also home to migratory birds and provides breathtaking sunset views, making it a perfect blend of adventure and relaxation. "
                        + "Entry: Free. Open 24 hours.",
                String.valueOf(R.drawable.ship),
                String.valueOf(R.drawable.mughsail), "Dhofar"));

        placesList.add(new TouristPlace("Masirah Island", "Beach Sites", 20.6000, 58.9000,
                "Masirah Island is Oman’s largest island, located off the coast of Al Wusta. "
                        + "It is famous for its pristine beaches, turquoise waters, and diverse marine life. "
                        + "Visitors can enjoy kitesurfing, diving, and turtle watching, as the island hosts four species of nesting turtles. "
                        + "The island is also home to migratory birds, making it a paradise for eco-tourism and adventure seekers. "
                        + "Entry: Free (Ferry ticket separate). Open 24 hours.",
                String.valueOf(R.drawable.ship),
                String.valueOf(R.drawable.masirahisland),"Al Wusta"));

        placesList.add(new TouristPlace("Al Hallaniyat Islands", "Beach Sites", 17.5000, 56.0000,
                "The Al Hallaniyat Islands, located off the coast of Dhofar but accessible from Al Wusta, are famous for their rich marine biodiversity. "
                        + "They are a prime destination for diving, offering encounters with dolphins, whales, and colorful coral reefs. "
                        + "Visitors can enjoy boat trips, fishing, and underwater exploration, making them one of Oman’s most adventurous island experiences. "
                        + "Entry: Paid (Boat & diving tour) - 30-50 OMR per person. Opening hours: Day tours from 7:00 AM.",
                String.valueOf(R.drawable.ship),
                String.valueOf(R.drawable.hallaniyatislands),"Dhofar"));

        placesList.add(new TouristPlace("Bar Al Hikman", "Beach Sites", 20.5000, 58.0000,
                "Bar Al Hikman in Al Wusta is a remote paradise where the desert meets the sea. "
                        + "It is famous for shallow turquoise waters stretching for miles, flocks of flamingos, and fiery sunsets. "
                        + "Visitors can enjoy kayaking, birdwatching, and camping under the stars. "
                        + "The area is untouched, making it ideal for eco-tourism and off-grid adventures. "
                        + "Entry: Free. Open 24 hours.",
                String.valueOf(R.drawable.ship),
                String.valueOf(R.drawable.barhikman),"Al Wusta"));

        placesList.add(new TouristPlace("Ras Madraka Beach", "Beach Sites", 19.7000, 57.7000,
                "Ras Madraka in Al Wusta is known for its desert cliffs plunging into the blue ocean. "
                        + "The beach offers cinematic scenery, strong winds, and quiet surroundings. "
                        + "It is perfect for 4x4 adventures, fishing, and camping. "
                        + "Few visitors come here, so it remains a hidden gem for solitude seekers. "
                        + "Entry: Free. Open 24 hours.",
                String.valueOf(R.drawable.ship),
                String.valueOf(R.drawable.rasmadraka),"Al Wusta"));

        placesList.add(new TouristPlace("Tiwi Beach", "Beach Sites", 22.8000, 59.2000,
                "Tiwi Beach in Al Sharqiyah South is a local favorite with calm, clear waters and palm-lined shores. "
                        + "It is great for swimming, snorkeling, and sunset BBQs. "
                        + "Located just 10 minutes from Wadi Shab, visitors can combine beach relaxation with freshwater hiking adventures. "
                        + "The beach is easily accessible, making it a popular weekend escape. "
                        + "Entry: Free. Open 24 hours.",
                String.valueOf(R.drawable.ship),
                String.valueOf(R.drawable.tiwibeach),"South Sharqiyah"));

        placesList.add(new TouristPlace("Khaluf Beach", "Beach Sites", 20.4000, 57.3000,
                "Khaluf Beach in Al Wusta is famous for its blinding white sands and rolling dunes known as the Sugar Dunes. "
                        + "It is a surreal landscape where flamingos can be spotted along the shore. "
                        + "Visitors enjoy camping, photography, and sunrise views that feel otherworldly. "
                        + "The area is remote, requiring a 4WD vehicle, but rewards adventurers with unforgettable scenery. "
                        + "Entry: Free. Open 24 hours.",
                String.valueOf(R.drawable.ship),
                String.valueOf(R.drawable.khalufbeach),"Al Wusta"));

        placesList.add(new TouristPlace("Ras Al Jinz Beach", "Beach Sites", 22.3500, 59.8000,
                "Ras Al Jinz in Al Sharqiyah South is world-famous for its turtle nesting grounds. "
                        + "Thousands of green turtles come ashore between May and September to lay eggs. "
                        + "Visitors can join guided night tours to witness this magical event. "
                        + "The beach also offers pristine sands and eco-lodge facilities, making it a blend of conservation and tourism. "
                        + "Entry: Paid (Turtle watching tour) - 5 OMR. Tours at 8:30 PM & 9:30 PM (Booking required).",
                String.valueOf(R.drawable.ship),
                String.valueOf(R.drawable.rasaljinz),"South Sharqiyah"));

        placesList.add(new TouristPlace("Sibi Island", "Beach Sites", 26.2100, 56.2600,
                "Sibi Island in Musandam is a small island known for its pristine beaches and rich marine biodiversity. "
                        + "It is popular for snorkeling, diving, and fishing trips. "
                        + "Visitors can enjoy boat rides from Khasab and explore coral reefs teeming with colorful fish. "
                        + "Entry: Paid (Boat trip) - 15-25 OMR per person. Opening hours: Day tours from 8:00 AM.",
                String.valueOf(R.drawable.ship),
                String.valueOf(R.drawable.sibiisland), "Musandam"));

        placesList.add(new TouristPlace("Telegraph Island", "Beach Sites", 26.1970, 56.2470,
                "Telegraph Island in Musandam is a historic site once used by the British for a telegraph station in the 19th century. "
                        + "Surrounded by turquoise waters and dramatic fjords, it is now a popular stop for dhow cruises. "
                        + "Visitors can snorkel, swim, and explore the ruins of the old station, while enjoying breathtaking views of the Strait of Hormuz. "
                        + "Entry: Paid (Dhow cruise) - 15-25 OMR per person. Opening hours: Tours from 8:00 AM - 5:00 PM.",
                String.valueOf(R.drawable.ship),
                String.valueOf(R.drawable.telegraphisland), "Musandam"));

        placesList.add(new TouristPlace("Khor Najd", "Beach Sites", 26.2200, 56.2400,
                "Khor Najd is a secluded bay in Musandam, famous for its panoramic viewpoint overlooking the fjords. "
                        + "The area is ideal for camping, fishing, and photography, offering a peaceful escape surrounded by rugged mountains and calm waters. "
                        + "It is one of Musandam’s hidden gems, accessible by a steep mountain road. "
                        + "Entry: Free. Open 24 hours.",
                String.valueOf(R.drawable.ship),
                String.valueOf(R.drawable.khornajd), "Musandam"));

        placesList.add(new TouristPlace("Strait of Hormuz", "Beach Sites", 26.0000, 56.2500,
                "The Strait of Hormuz is one of the world’s most strategic waterways, connecting the Arabian Gulf to the Indian Ocean. "
                        + "In Musandam, visitors can enjoy boat tours showcasing dramatic cliffs, dolphin watching, and views of international shipping lanes. "
                        + "It is a destination combining natural beauty with global significance. "
                        + "Entry: Paid (Boat tour) - 15-25 OMR per person. Opening hours: Tours from 8:00 AM - 5:00 PM.",
                String.valueOf(R.drawable.ship),
                String.valueOf(R.drawable.hormuz), "Musandam"));

        placesList.add(new TouristPlace("Sohar Beach", "Beach Sites", 24.3400, 56.7300,
                "Sohar Beach is a popular coastal destination in North Batinah. "
                        + "It offers long sandy shores, family picnic areas, and views of traditional fishing boats. "
                        + "Visitors can enjoy swimming, jogging along the corniche, and dining at nearby seafood restaurants. "
                        + "Entry: Free. Open 24 hours.",
                String.valueOf(R.drawable.ship),
                String.valueOf(R.drawable.soharbeach), "North Batinah"));

// Adventure Sites
        placesList.add(new TouristPlace("Jebel Shams", "Adventure Sites", 23.2376, 57.2649,
                "The highest peak in Oman, known as the Mountain of the Sun. "
                        + "It overlooks Wadi Ghul, often called the Grand Canyon of Arabia. "
                        + "The area is popular for trekking, camping, and stargazing. "
                        + "It offers challenging trails and breathtaking views for adventure lovers. "
                        + "Entry: Free (4WD required). Opening hours: Open 24 hours (Best during daylight).",
                String.valueOf(R.drawable.adventure1),
                String.valueOf(R.drawable.jebelshams3),"Al Dakhiliyah"));

        placesList.add(new TouristPlace("Wadi Al Abyad", "Adventure Sites", 23.4105, 57.6669,
                "White Valley, named for its striking white rocks and flowing streams. "
                        + "It is ideal for off-road driving, hiking, and exploring natural pools. "
                        + "The wadi is surrounded by villages and offers a mix of adventure and cultural experiences. "
                        + "Entry: Free. Opening hours: Open 24 hours (Best visited 7:00 AM - 6:00 PM).",
                String.valueOf(R.drawable.adventure1),
                String.valueOf(R.drawable.wadiabyad),"South Batinah"));

        placesList.add(new TouristPlace("Dolphin Watching - Muscat", "Adventure Sites", 23.5821, 58.6064,
                "Boat tours in Muscat offer opportunities to watch dolphins and sometimes whales. "
                        + "It is a family-friendly activity showcasing Oman’s rich marine biodiversity. "
                        + "Tours often include snorkeling stops and scenic views of Muscat’s coastline. "
                        + "Entry: Paid - 15-25 OMR per person. Tours usually from 8:00 AM - 4:00 PM.",
                String.valueOf(R.drawable.adventure1),
                String.valueOf(R.drawable.dolphin), "Muscat"));

        placesList.add(new TouristPlace("Jebel Samhan", "Adventure Sites", 17.2000, 54.8000,
                "Jebel Samhan is a mountain range in Dhofar known for its dramatic cliffs and breathtaking views of the Arabian Sea. "
                        + "It is a popular destination for trekking, wildlife spotting, and adventure tourism. "
                        + "The area is home to the endangered Arabian leopard, adding ecological importance. "
                        + "Visitors can enjoy panoramic viewpoints, rugged trails, and the cool climate, making it ideal for adventure seekers. "
                        + "Entry: Free. Opening hours: Open 24 hours (Best during daylight).",
                String.valueOf(R.drawable.adventure1),
                String.valueOf(R.drawable.jebelsamhan),"Dhofar"));

        placesList.add(new TouristPlace("Mirbat Diving", "Adventure Sites", 16.9900, 54.7000,
                "Mirbat is a coastal town in Dhofar famous for its diving and snorkeling spots. "
                        + "The underwater world here is rich with coral reefs, colorful fish, and occasional sightings of turtles and rays. "
                        + "It is a top destination for adventure seekers who enjoy marine exploration. "
                        + "Visitors can also explore the historic town of Mirbat, combining cultural heritage with adventure tourism. "
                        + "Entry: Paid (Diving tour) - 25-40 OMR per person. Opening hours: 8:00 AM - 5:00 PM.",
                String.valueOf(R.drawable.adventure1),
                String.valueOf(R.drawable.mirbatdiving), "Dhofar"));

        placesList.add(new TouristPlace("Ayn Athum Cave", "Adventure Sites", 17.1500, 54.6000,
                "Ayn Athum Cave is a natural limestone cave located near Salalah. "
                        + "It is surrounded by lush greenery during the Khareef season, making it a scenic adventure spot. "
                        + "Visitors can hike to the cave, explore its interior, and enjoy the cool atmosphere inside. "
                        + "The area is popular for photography, picnics, and nature walks, offering a mix of adventure and relaxation. "
                        + "Entry: Free. Opening hours: Open 24 hours (Best during Khareef season).",
                String.valueOf(R.drawable.adventure1),
                String.valueOf(R.drawable.aynathum), "Dhofar"));

        placesList.add(new TouristPlace("Ayn Khor Waterfall", "Adventure Sites", 17.2500, 54.3500,
                "Ayn Khor is a seasonal waterfall in Dhofar that becomes active during the Khareef season. "
                        + "Surrounded by mountains and greenery, it is a favorite spot for hikers and adventure lovers. "
                        + "Visitors can trek to the waterfall, enjoy the fresh air, and capture stunning views of cascading water. "
                        + "The site is less crowded, making it perfect for those seeking a peaceful adventure. "
                        + "Entry: Free. Opening hours: Open 24 hours (Best during Khareef season).",
                String.valueOf(R.drawable.adventure1),
                String.valueOf(R.drawable.aynkhor), "Dhofar"));

        placesList.add(new TouristPlace("Western Hajar Mountains", "Adventure Sites", 23.2000, 57.0000,
                "The Western Hajar Mountains are a rugged range offering dramatic cliffs, deep wadis, and scenic trails. "
                        + "They are part of the Al Hajar mountain range, known for their geological diversity and traditional villages nestled in valleys. "
                        + "It is a popular destination for trekking, rock climbing, and camping, with trails ranging from easy walks to challenging climbs. "
                        + "Visitors can enjoy panoramic views, spot wildlife such as mountain goats and falcons, and explore terraced farms growing pomegranates and roses. "
                        + "The region also preserves Omani heritage through ancient forts and falaj irrigation systems. "
                        + "Entry: Free. Opening hours: Open 24 hours.",
                String.valueOf(R.drawable.adventure1),
                String.valueOf(R.drawable.hajar),"Al Dakhiliyah"));

        placesList.add(new TouristPlace("Comb Mount", "Adventure Sites", 23.3000, 57.2000,
                "Comb Mount is a striking peak in Oman, named for its comb-like ridges that resemble the teeth of a comb. "
                        + "It is a destination for hikers and adventure seekers, offering challenging trails and breathtaking views of surrounding valleys. "
                        + "The area is rich in geological formations, showcasing unique rock layers shaped by millions of years of erosion. "
                        + "Visitors can enjoy photography, birdwatching, and exploring nearby villages that maintain traditional lifestyles. "
                        + "The mountain is also a popular spot for sunrise and sunset treks. "
                        + "Entry: Free. Opening hours: Open 24 hours.",
                String.valueOf(R.drawable.adventure1),
                String.valueOf(R.drawable.comb),"Al Dhahirah"));

        placesList.add(new TouristPlace("Wadi Dhank", "Adventure Sites", 23.6000, 56.5000,
                "Wadi Dhank is a hidden gem in Oman, known for its dramatic cliffs, flowing streams, and palm groves. "
                        + "It is ideal for hiking, off-road driving, and exploring traditional villages nearby. "
                        + "The wadi features natural pools perfect for swimming, shaded picnic spots, and ancient falaj systems that still irrigate farms. "
                        + "Visitors can discover caves, enjoy birdwatching, and experience authentic Omani hospitality in nearby communities. "
                        + "The area is especially beautiful during cooler months when water flows more abundantly. "
                        + "Entry: Free. Opening hours: Open 24 hours.",
                String.valueOf(R.drawable.adventure1),
                String.valueOf(R.drawable.dhank),"Al Dhahirah"));

        placesList.add(new TouristPlace("Flax Cave", "Adventure Sites", 23.4000, 56.6000,
                "Flax Cave is a natural limestone cave famous for its unique rock formations and cool interior. "
                        + "It is a destination for explorers and adventure lovers, offering opportunities for hiking and cave exploration. "
                        + "The cave is surrounded by scenic landscapes, making it perfect for photography and nature walks. "
                        + "Inside, visitors can see stalactites and stalagmites formed over thousands of years, adding geological significance. "
                        + "The area around the cave is also rich in biodiversity, with native plants and small wildlife inhabiting the rocky terrain. "
                        + "Entry: Free. Opening hours: Open 24 hours.",
                String.valueOf(R.drawable.adventure1),
                String.valueOf(R.drawable.flax),"Al Dhahirah"));

        placesList.add(new TouristPlace("Wadi Al-Jizi", "Adventure Sites", 24.2500, 56.7500,
                "Wadi Al-Jizi near Sohar is famous for its flowing streams, palm groves, and dramatic rock formations. "
                        + "It is ideal for hiking, off-road driving, and picnics. "
                        + "Visitors can explore natural pools, caves, and enjoy authentic Omani hospitality in nearby villages. "
                        + "Entry: Free. Opening hours: Open 24 hours.",
                String.valueOf(R.drawable.adventure1),
                String.valueOf(R.drawable.wadijizi), "North Batinah"));

        // Save all default places to database
        for (TouristPlace place : placesList) {
            dbHelper.addPlace(place);
        }

        Toast.makeText(this, "Default places loaded successfully", Toast.LENGTH_SHORT).show();
    }

    private void setupRecyclerView() {
        adapter = new PlaceAdapter(placesList, this::showAddEditDialog, this::deletePlace);
        recyclerView.setAdapter(adapter);
    }

    /**
     * Show Add/Edit Dialog
     */
    private void showAddEditDialog(TouristPlace placeToEdit) {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_edit_place, null);

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setView(dialogView);
        AlertDialog dialog = builder.create();

        TextInputEditText etName = dialogView.findViewById(R.id.et_place_name);
        TextInputEditText etType = dialogView.findViewById(R.id.et_place_type);
        TextInputEditText etLat = dialogView.findViewById(R.id.et_latitude);
        TextInputEditText etLng = dialogView.findViewById(R.id.et_longitude);
        TextInputEditText etDescription = dialogView.findViewById(R.id.et_description);
        AutoCompleteTextView etGovernorate = dialogView.findViewById(R.id.et_governorate);

        MaterialButton btnChooseSmall = dialogView.findViewById(R.id.btn_choose_small_icon);
        MaterialButton btnChooseLarge = dialogView.findViewById(R.id.btn_choose_large_image);
        Button btnSave = dialogView.findViewById(R.id.btn_save);
        Button btnCancel = dialogView.findViewById(R.id.btn_cancel);

        ArrayAdapter<CharSequence> adapterGov = ArrayAdapter.createFromResource(
                this, R.array.governorates_array, android.R.layout.simple_dropdown_item_1line);
        etGovernorate.setAdapter(adapterGov);

        btnChooseSmall.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            startActivityForResult(intent, 1001);
        });

        btnChooseLarge.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            startActivityForResult(intent, 1002);
        });

        if (placeToEdit != null) {
            etName.setText(placeToEdit.getName());
            etType.setText(placeToEdit.getType());
            etLat.setText(String.valueOf(placeToEdit.getLat()));
            etLng.setText(String.valueOf(placeToEdit.getLng()));
            etDescription.setText(placeToEdit.getDescription());
            if (placeToEdit.getGovernorate() != null) {
                etGovernorate.setText(placeToEdit.getGovernorate());
            }
        }

        btnSave.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String type = etType.getText().toString().trim();
            String latStr = etLat.getText().toString().trim();
            String lngStr = etLng.getText().toString().trim();
            String desc = etDescription.getText().toString().trim();
            String governorate = etGovernorate.getText().toString().trim();

            if (name.isEmpty() || type.isEmpty() || latStr.isEmpty() || lngStr.isEmpty() || governorate.isEmpty()) {
                Toast.makeText(this, "All fields are required!", Toast.LENGTH_SHORT).show();
                return;
            }

            double lat = Double.parseDouble(latStr);
            double lng = Double.parseDouble(lngStr);

            if (placeToEdit == null) {
                TouristPlace newPlace = new TouristPlace(name, type, lat, lng, desc,
                        selectedSmallIconUri != null ? selectedSmallIconUri.toString() : "",
                        selectedLargeImageUri != null ? selectedLargeImageUri.toString() : "",
                        governorate);

                dbHelper.addPlace(newPlace);
                placesList.add(newPlace);
                Toast.makeText(this, "New Place Added Successfully", Toast.LENGTH_SHORT).show();
            } else {
                placeToEdit.setName(name);
                placeToEdit.setType(type);
                placeToEdit.setDescription(desc);
                placeToEdit.setGovernorate(governorate);

                if (selectedSmallIconUri != null)
                    placeToEdit.setSmallIconUri(selectedSmallIconUri.toString());
                if (selectedLargeImageUri != null)
                    placeToEdit.setLargeImageUri(selectedLargeImageUri.toString());

                dbHelper.updatePlace(placeToEdit);
                Toast.makeText(this, "Place Updated Successfully", Toast.LENGTH_SHORT).show();
            }

            adapter.notifyDataSetChanged();
            dialog.dismiss();
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setLayout(
                    (int) (getResources().getDisplayMetrics().widthPixels * 0.95),
                    (int) (getResources().getDisplayMetrics().heightPixels * 0.92)
            );
            dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK && data != null) {
            Uri uri = data.getData();
            if (requestCode == 1001) {
                selectedSmallIconUri = uri;
                Toast.makeText(this, "Small Icon Selected", Toast.LENGTH_SHORT).show();
            } else if (requestCode == 1002) {
                selectedLargeImageUri = uri;
                Toast.makeText(this, "Large Image Selected", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void deletePlace(TouristPlace place) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Place")
                .setMessage("Are you sure you want to delete " + place.getName() + "?")
                .setPositiveButton("Yes, Delete", (dialog, which) -> {
                    dbHelper.deletePlace(place.getId());
                    placesList.remove(place);
                    adapter.notifyDataSetChanged();
                    Toast.makeText(this, "Place Deleted Successfully", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}