# SafePath Kolkata — Web Frontend

SafePath Kolkata is a women's safety navigation dashboard designed to estimate route safety, recommend well-lit transit corridors, and provide rapid emergency support throughout Kolkata.

The web frontend is built using standard web technologies (**HTML5**, **CSS3**, and **Vanilla JavaScript**) integrated with **Leaflet.js** and **OpenStreetMap**. It runs directly in all modern desktop and mobile browsers.

---

## 🎨 Visual Design & Theme

- **Palette**: Navy Blue (`#0a192f`, `#0f2744`), Teal & Cyan Safety Accents (`#0d9488`, `#14b8a6`), Emerald (`#10b981`), Alert Crimson (`#dc2626`), Warning Amber (`#f59e0b`), and Crisp White cards.
- **Typography**: Clean modern typefaces (`Inter` and `Outfit`) loaded via Google Fonts.
- **Layout**: Fully responsive layout featuring a collapsible sidebar, top navigation bar with live Kolkata time, two-column interactive map workspace, and mobile navigation drawer.
- **Card-based UI**: Subtle shadows, distinct elevation, pill badges, and interactive controls.

---

## 🚀 Key Features

1. **Dashboard & Sidebar Navigation**
   - Clean switching between main application sections:
     - *Route Navigation*
     - *Community Reports*
     - *Emergency Contacts*
     - *SOS Safety Center*
     - *Route History*
     - *My Profile & Settings*
   - Real-time indicator for Kolkata IST local time.
   - Dynamic badges reflecting total community reports and trusted emergency contacts.

2. **Interactive Kolkata Map (Leaflet.js + OpenStreetMap)**
   - Centered on Kolkata (`22.5726° N, 88.3639° E`, zoom level 13).
   - Clear tile rendering via OpenStreetMap CDN.
   - Custom SVG map markers for:
     - Source (Teal pin)
     - Destination (Crimson pin)
     - Kolkata Police Stations & Booths (Navy/Blue badge)
     - 24x7 Safe Transit Hubs (Green pin)
     - Community Hazard Reports (Amber/Red pins)
   - Interactive layer filter toggles (Police stations, Community hazards, Safe transit zones).
   - One-click "Center Kolkata" control.
   - Click-to-pin support for setting route origin or destination directly on the map.

3. **Route Planning with Kolkata Landmark Presets**
   - Text inputs with input validation for Source and Destination.
   - Quick-select chip buttons for major Kolkata hubs:
     - *Howrah Railway Station*
     - *Sealdah Railway Station*
     - *Esplanade (Dharmatala)*
     - *Park Street*
     - *Salt Lake Sector V*
     - *Victoria Memorial*
     - *Jadavpur University*
     - *Netaji Subhash Chandra Bose International Airport (CCU)*
   - Current location detection.
   - One-click Source / Destination swap button.

4. **Route Preference Selection**
   - **SAFEST**: Prioritizes well-lit arterial avenues (e.g., Maa Flyover, EM Bypass, Central Avenue), active CCTV transit zones, and proximity to Kolkata Police kiosks.
   - **FASTEST**: Direct high-speed routing via arterial expressways and flyovers.
   - **SHORTEST**: Direct geometric minimum distance routing.

5. **Route Information Panel & Step-by-Step Directions**
   - Real-time routing integration via public OpenStreetMap OSRM driving engine.
   - Resilient Kolkata road network fallback for offline or rate-limited environments.
   - Route metrics card displaying:
     - Estimated distance (km)
     - Estimated duration (mins)
     - Corridor safety index (e.g., 94/100)
     - Police assistance kiosks on route
     - Street lighting index progress bar
     - Monitored arterial road ratio progress bar
   - Turn-by-turn direction steps with distance breakdown.
   - "Share Live Trip" link and "Bookmark Route" actions.

6. **Community Incident Report Interface**
   - Local safety observations, dark spots, and road hazards across Kolkata.
   - Filter by hazard category (*Poor Lighting*, *Harassment*, *Deserted Area*, *Road Obstruction*).
   - "Report Safety Hazard" modal with client-side form validation (type, landmark, severity, time, and description).
   - Immediately pins new hazard reports to the Leaflet map and updates badge counters.
   - Saved locally in browser storage (`localStorage`).

7. **Emergency Contacts Circle**
   - Manage trusted emergency contacts (family members, friends, and guardians).
   - Add, edit, and delete contacts with form validation (checks name and minimum 10-digit phone number).
   - Instant action triggers:
     - "Send Alert": Dispatches emergency notification with live location coordinates.
     - "Call Contact": Quick-connects call to the trusted contact.

8. **SOS Confirmation & Active Safety Center**
   - Accessible via Header SOS button, Mobile SOS button, or dedicated Safety Center view.
   - **Accidental Trigger Protection**: 5-second cancelable countdown timer with audible synth warning beeps (via Web Audio API) and visual pulse.
   - "Trigger Now" instant override button.
   - **Active SOS State Screen**:
     - Visual high-priority broadcast beacon.
     - Real-time alert dispatch log.
     - Direct one-touch links for official Kolkata emergency numbers:
       - **1090**: Kolkata Women Helpline
       - **112**: National Emergency Service
       - **100**: Kolkata Police Control Room
       - **1091**: Women in Distress Helpline
       - **033-2214-3230**: Lalbazar Central Police HQ

9. **My Profile & Settings**
   - Personal profile overview with avatar, neighborhood, and contact information.
   - Emergency medical information (blood group, medical notes).
   - "Edit Profile Information" modal enabling users to update and save personal details directly.
   - Activity overview statistics (trusted contacts, saved routes, contributed reports).
   - Customizable safety preferences (auto-prioritize well-lit roads, police checkpoint weighting, alert audio siren, night check-in alerts).
   - Privacy and security settings overview.
   - Application version and jurisdiction details.

10. **Recent Route History**
    - Automatically records searched routes to `localStorage`.
    - Shows origin, destination, route preference, distance, and duration.
    - "View on Map" button instantly re-plots the route on the Leaflet map.
    - "Clear History" button with confirmation.

---

## 📁 File Structure

```
safepath-web/
├── index.html       # Semantic HTML5 layout, modals, sidebar, topbar, and views
├── style.css        # Navy/teal styling, responsive layouts, components, and animations
├── app.js           # Leaflet map orchestration, OSRM routing, state management, and UI logic
└── README.md        # Project documentation, feature overview, and instructions
```

---

## 💻 How to Run

No build tools, compilation, or web servers are required.

### Option 1: Direct File Opening
Double-click `index.html` in your file explorer to open it directly in Google Chrome, Microsoft Edge, Mozilla Firefox, or Safari.

### Option 2: Local Static Server (Optional)
If running through a local development server:

```powershell
# Using Python 3 built-in HTTP server:
cd d:\SafePath-Kolkata\safepath-web
python -m http.server 3000
```
Then visit `http://localhost:3000` in your web browser.
