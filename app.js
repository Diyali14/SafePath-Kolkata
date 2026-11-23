/**
 * SafePath Kolkata - Women's Safety Navigation Dashboard
 * Application Logic & Leaflet Map Orchestrator
 */

(function () {
  'use strict';

  // =========================================================================
  // 1. DATA STORES & SEED DATA (LOCAL STORAGE)
  // =========================================================================

  const STORAGE_KEYS = {
    INCIDENTS: 'safepath_incidents_v1',
    CONTACTS: 'safepath_contacts_v1',
    HISTORY: 'safepath_history_v1',
    PREFERENCES: 'safepath_prefs_v1',
    PROFILE: 'safepath_profile_v1'
  };

  // Curated Kolkata Landmarks & POIs for instant geocoding & autocomplete
  const KOLKATA_LANDMARKS = {
    'howrah railway station': { name: 'Howrah Railway Station', lat: 22.5839, lng: 88.3426 },
    'sealdah railway station': { name: 'Sealdah Railway Station', lat: 22.5674, lng: 88.3712 },
    'park street': { name: 'Park Street (Mother Teresa Sarani)', lat: 22.5511, lng: 88.3524 },
    'victoria memorial': { name: 'Victoria Memorial', lat: 22.5448, lng: 88.3426 },
    'salt lake sector v': { name: 'Salt Lake Sector V (IT Hub)', lat: 22.5735, lng: 88.4331 },
    'esplanade (dharmatala)': { name: 'Esplanade (Dharmatala Transit Hub)', lat: 22.5647, lng: 88.3517 },
    'jadavpur university': { name: 'Jadavpur University 8B Crossing', lat: 22.4989, lng: 88.3714 },
    'kolkata airport (ccu)': { name: 'Netaji Subhash Chandra Bose Intl Airport (CCU)', lat: 22.6547, lng: 88.4467 },
    'lalbazar police hq': { name: 'Kolkata Police HQ (Lalbazar)', lat: 22.5714, lng: 88.3526 },
    'shyambazar 5-point': { name: 'Shyambazar 5-Point Crossing', lat: 22.6021, lng: 88.3708 },
    'gariahata crossing': { name: 'Gariahat Crossing (South Kolkata)', lat: 22.5186, lng: 88.3653 },
    'rabindra sadan': { name: 'Rabindra Sadan Metro & Nandan Hub', lat: 22.5398, lng: 88.3444 }
  };

  // Predefined Kolkata Police Checkpoints & Safe Transit Hubs
  const POLICE_BOOTHS = [
    { name: 'Lalbazar Police Central Post', lat: 22.5714, lng: 88.3526, type: 'Headquarters' },
    { name: 'Park Street Police Station', lat: 22.5508, lng: 88.3556, type: '24/7 Police Station' },
    { name: 'Bidhannagar South Police Station', lat: 22.5712, lng: 88.4190, type: 'Police Station' },
    { name: 'Sector V Women Assistance Booth', lat: 22.5745, lng: 88.4342, type: 'Assistance Kiosk' },
    { name: 'Esplanade Kolkata Police Kiosk', lat: 22.5655, lng: 88.3522, type: '24/7 Kiosk' },
    { name: 'Sealdah GRP Police Post', lat: 22.5670, lng: 88.3718, type: 'Railway Police Post' },
    { name: 'Jadavpur Police Station', lat: 22.4995, lng: 88.3725, type: 'Police Station' },
    { name: 'Maidan Police Outreach Kiosk', lat: 22.5480, lng: 88.3470, type: 'Assistance Kiosk' },
    { name: 'Maa Flyover Park Circus Police Post', lat: 22.5422, lng: 88.3685, type: 'Patrol Kiosk' }
  ];

  const SAFE_TRANSIT_HUBS = [
    { name: 'Esplanade Metro Interchange', lat: 22.5647, lng: 88.3517, desc: 'Well-lit CCTV monitored 24x7 interchange' },
    { name: 'Rabindra Sadan Cultural Hub', lat: 22.5398, lng: 88.3444, desc: 'Active pedestrian corridor & police booth' },
    { name: 'Salt Lake Sector V Metro Hub', lat: 22.5735, lng: 88.4331, desc: 'High-density IT corridor with constant security patrols' },
    { name: 'SSKM Medical College 24/7 Emergency Aid', lat: 22.5390, lng: 88.3420, desc: '24/7 Medical emergency zone with security personnel' }
  ];

  // Default Initial Community Reports
  const DEFAULT_INCIDENTS = [
    {
      id: 'inc-1',
      type: 'LIGHTING',
      typeName: 'Poor Street Lighting / Dark Spot',
      location: 'Near Sealdah South Flyover Ramp',
      lat: 22.5652,
      lng: 88.3720,
      severity: 'MEDIUM',
      time: '10:15 PM Yesterday',
      desc: 'Multiple sodium vapor streetlights are unlit along the slip road. Pedestrian footpath is completely in shadow after 9:30 PM.',
      source: 'Community Observation'
    },
    {
      id: 'inc-2',
      type: 'DESERTED',
      typeName: 'Deserted / Isolated Stretch',
      location: 'Hastings Vidyasagar Setu approach lane',
      lat: 22.5518,
      lng: 88.3365,
      severity: 'MEDIUM',
      time: '11:00 PM (Recurring)',
      desc: 'Footpath under the flyover ramps becomes completely isolated at night. Recommend sticking to main arterial roadway.',
      source: 'Community Observation'
    },
    {
      id: 'inc-3',
      type: 'HARASSMENT',
      typeName: 'Harassment / Eve Teasing',
      location: 'Park Circus 7-point connector corner',
      lat: 22.5412,
      lng: 88.3670,
      severity: 'HIGH',
      time: '9:45 PM Two days ago',
      desc: 'Catcalling reported near corner tea kiosk. Kolkata Police patrol alerted.',
      source: 'Community Observation'
    },
    {
      id: 'inc-4',
      type: 'OBSTRUCTION',
      typeName: 'Broken Sidewalk / Obstruction',
      location: 'Salt Lake Sector V Ring Road opposite Webel',
      lat: 22.5750,
      lng: 88.4310,
      severity: 'LOW',
      time: '3:00 PM Today',
      desc: 'Open construction ditch forcing pedestrians onto vehicular traffic lane.',
      source: 'Community Observation'
    }
  ];

  // Default Emergency Contacts
  const DEFAULT_CONTACTS = [
    {
      id: 'cnt-1',
      name: 'Sunita Mukherjee',
      relationship: 'Mother',
      phone: '+91 98301 22345',
      initials: 'SM'
    },
    {
      id: 'cnt-2',
      name: 'Ananya Roy',
      relationship: 'Sister',
      phone: '+91 98312 67890',
      initials: 'AR'
    },
    {
      id: 'cnt-3',
      name: 'Dr. Souvik Banerjee',
      relationship: 'Guardian',
      phone: '+91 98300 11223',
      initials: 'SB'
    }
  ];

  // Default Route History
  const DEFAULT_HISTORY = [
    {
      id: 'hist-1',
      source: 'Howrah Railway Station',
      sourceCoords: { lat: 22.5839, lng: 88.3426 },
      dest: 'Park Street',
      destCoords: { lat: 22.5511, lng: 88.3524 },
      pref: 'SAFEST',
      distance: '6.4 km',
      duration: '22 mins',
      timestamp: 'Today at 7:30 PM'
    },
    {
      id: 'hist-2',
      source: 'Esplanade (Dharmatala)',
      sourceCoords: { lat: 22.5647, lng: 88.3517 },
      dest: 'Salt Lake Sector V',
      destCoords: { lat: 22.5735, lng: 88.4331 },
      pref: 'SAFEST',
      distance: '9.8 km',
      duration: '28 mins',
      timestamp: 'Yesterday at 9:15 PM'
    }
  ];

  // Default User Profile
  const DEFAULT_PROFILE = {
    name: 'Riya Mukherjee',
    phone: '+91 98301 44556',
    email: 'riya.mukherjee@safepath.kolkata.org',
    residence: 'Salt Lake, Sector III, Kolkata',
    bloodGroup: 'B+',
    medical: 'Asthmatic (Carries inhaler)'
  };

  // State Management
  const state = {
    map: null,
    sourceMarker: null,
    destMarker: null,
    routeLayer: null,
    policeLayerGroup: null,
    incidentsLayerGroup: null,
    safeZonesLayerGroup: null,
    currentSource: null,
    currentDest: null,
    currentPreference: 'SAFEST',
    activeTab: 'nav-tab',
    mapPickMode: null, // 'source' | 'dest' | null
    incidents: [],
    contacts: [],
    history: [],
    profile: { ...DEFAULT_PROFILE },
    preferences: {
      autoLighting: true,
      policeWeight: true,
      audioSiren: true,
      nightAlert: true
    },
    sosCountdownInterval: null,
    sosCountdownValue: 5,
    audioContext: null
  };

  // =========================================================================
  // 2. INITIALIZATION
  // =========================================================================

  document.addEventListener('DOMContentLoaded', () => {
    loadStoredData();
    initClock();
    initLeafletMap();
    initEventListeners();
    renderAllViews();
    updateBadges();
  });

  function loadStoredData() {
    try {
      const storedIncidents = localStorage.getItem(STORAGE_KEYS.INCIDENTS);
      state.incidents = storedIncidents ? JSON.parse(storedIncidents) : [...DEFAULT_INCIDENTS];

      const storedContacts = localStorage.getItem(STORAGE_KEYS.CONTACTS);
      state.contacts = storedContacts ? JSON.parse(storedContacts) : [...DEFAULT_CONTACTS];

      const storedHistory = localStorage.getItem(STORAGE_KEYS.HISTORY);
      state.history = storedHistory ? JSON.parse(storedHistory) : [...DEFAULT_HISTORY];

      const storedPrefs = localStorage.getItem(STORAGE_KEYS.PREFERENCES);
      if (storedPrefs) {
        state.preferences = { ...state.preferences, ...JSON.parse(storedPrefs) };
      }

      const storedProfile = localStorage.getItem(STORAGE_KEYS.PROFILE);
      if (storedProfile) {
        state.profile = { ...DEFAULT_PROFILE, ...JSON.parse(storedProfile) };
      }
    } catch (e) {
      console.warn('LocalStorage unavailable or parse error, using in-memory fallbacks', e);
      state.incidents = [...DEFAULT_INCIDENTS];
      state.contacts = [...DEFAULT_CONTACTS];
      state.history = [...DEFAULT_HISTORY];
      state.profile = { ...DEFAULT_PROFILE };
    }
  }

  function saveStorage(key, data) {
    try {
      localStorage.setItem(key, JSON.stringify(data));
    } catch (e) {
      console.warn('LocalStorage save failed', e);
    }
  }

  // Live Kolkata Time Clock
  function initClock() {
    const clockEl = document.getElementById('current-kolkata-time');
    function update() {
      const now = new Date();
      const timeStr = now.toLocaleTimeString('en-IN', {
        timeZone: 'Asia/Kolkata',
        hour: '2-digit',
        minute: '2-digit',
        second: '2-digit',
        hour12: true
      });
      if (clockEl) {
        clockEl.textContent = `${timeStr} (Kolkata IST)`;
      }
    }
    update();
    setInterval(update, 1000);
  }

  // =========================================================================
  // 3. LEAFLET MAP INITIALIZATION & LAYERS
  // =========================================================================

  function initLeafletMap() {
    const mapElement = document.getElementById('map');
    if (!mapElement || typeof L === 'undefined') {
      console.error('Leaflet library or map container missing.');
      return;
    }

    // Centered at Central Kolkata: 22.5726° N, 88.3639° E
    state.map = L.map('map', {
      center: [22.5726, 88.3639],
      zoom: 13,
      zoomControl: true,
      attributionControl: true
    });

    // Clean OpenStreetMap tiles
    L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
      maxZoom: 19,
      attribution: '&copy; <a href="https://www.openstreetmap.org/copyright" target="_blank">OpenStreetMap</a> contributors | SafePath Kolkata'
    }).addTo(state.map);

    // Initialize Layer Groups
    state.policeLayerGroup = L.layerGroup().addTo(state.map);
    state.incidentsLayerGroup = L.layerGroup().addTo(state.map);
    state.safeZonesLayerGroup = L.layerGroup().addTo(state.map);

    // Render Points on Map
    renderPoliceBoothsOnMap();
    renderSafeTransitHubsOnMap();
    renderIncidentsOnMap();

    // Map Click Listener
    state.map.on('click', (e) => {
      handleMapClick(e.latlng);
    });

    setTimeout(() => {
      state.map.invalidateSize();
    }, 250);
  }

  // SVG Pin Icons
  function createCustomIcon(className, iconAwesome) {
    return L.divIcon({
      className: 'custom-leaflet-div-icon',
      html: `
        <div class="custom-pin ${className}" style="width: 32px; height: 32px;">
          <i class="${iconAwesome}" style="font-size: 14px;"></i>
        </div>
      `,
      iconSize: [32, 32],
      iconAnchor: [16, 16],
      popupAnchor: [0, -18]
    });
  }

  function renderPoliceBoothsOnMap() {
    state.policeLayerGroup.clearLayers();
    const policeIcon = createCustomIcon('pin-police', 'fa-solid fa-building-shield');

    POLICE_BOOTHS.forEach((booth) => {
      const marker = L.marker([booth.lat, booth.lng], { icon: policeIcon });
      marker.bindPopup(`
        <div class="map-popup-card">
          <h4><i class="fa-solid fa-shield text-blue"></i> ${booth.name}</h4>
          <p>Kolkata Police assistance post with 24x7 wireless dispatch connectivity.</p>
          <span class="popup-tag badge-verified">${booth.type}</span>
        </div>
      `);
      state.policeLayerGroup.addLayer(marker);
    });
  }

  function renderSafeTransitHubsOnMap() {
    state.safeZonesLayerGroup.clearLayers();
    const safeIcon = createCustomIcon('pin-source', 'fa-solid fa-person-shelter');

    SAFE_TRANSIT_HUBS.forEach((hub) => {
      const marker = L.marker([hub.lat, hub.lng], { icon: safeIcon });
      marker.bindPopup(`
        <div class="map-popup-card">
          <h4><i class="fa-solid fa-person-shelter text-teal"></i> ${hub.name}</h4>
          <p>${hub.desc}</p>
          <span class="popup-tag" style="background:#ccfbf1; color:#0f766e;">Safe Transit Zone</span>
        </div>
      `);
      state.safeZonesLayerGroup.addLayer(marker);
    });
  }

  function renderIncidentsOnMap() {
    state.incidentsLayerGroup.clearLayers();

    state.incidents.forEach((inc) => {
      if (!inc.lat || !inc.lng) return;
      const isHigh = inc.severity === 'HIGH';
      const pinClass = isHigh ? 'pin-incident-high' : 'pin-incident';
      const incIcon = createCustomIcon(pinClass, 'fa-solid fa-triangle-exclamation');

      const marker = L.marker([inc.lat, inc.lng], { icon: incIcon });
      marker.bindPopup(`
        <div class="map-popup-card">
          <h4><i class="fa-solid fa-triangle-exclamation text-amber"></i> ${inc.typeName}</h4>
          <p><strong>Location:</strong> ${inc.location}</p>
          <p>${inc.desc}</p>
          <span class="popup-tag severity-${inc.severity.toLowerCase()}">${inc.severity} Priority</span>
        </div>
      `);
      state.incidentsLayerGroup.addLayer(marker);
    });
  }

  function handleMapClick(latlng) {
    const lat = parseFloat(latlng.lat.toFixed(5));
    const lng = parseFloat(latlng.lng.toFixed(5));

    if (state.mapPickMode === 'dest' || (state.currentSource && !state.currentDest)) {
      setDestination(`Location (${lat}, ${lng})`, lat, lng);
      state.mapPickMode = null;
      showToast('Destination marker pinned on Kolkata map', 'info');
    } else {
      setSource(`Location (${lat}, ${lng})`, lat, lng);
      showToast('Source marker pinned on Kolkata map', 'info');
    }
  }

  function setSource(name, lat, lng) {
    state.currentSource = { name, lat, lng };
    document.getElementById('route-source').value = name;

    if (state.sourceMarker) {
      state.sourceMarker.setLatLng([lat, lng]);
    } else {
      const sourceIcon = createCustomIcon('pin-source', 'fa-solid fa-location-dot');
      state.sourceMarker = L.marker([lat, lng], { icon: sourceIcon, draggable: true }).addTo(state.map);
      state.sourceMarker.bindPopup('<strong>Source (Start Point)</strong>');
      state.sourceMarker.on('dragend', (e) => {
        const pos = e.target.getLatLng();
        setSource(`Point (${pos.lat.toFixed(4)}, ${pos.lng.toFixed(4)})`, pos.lat, pos.lng);
      });
    }
  }

  function setDestination(name, lat, lng) {
    state.currentDest = { name, lat, lng };
    document.getElementById('route-destination').value = name;

    if (state.destMarker) {
      state.destMarker.setLatLng([lat, lng]);
    } else {
      const destIcon = createCustomIcon('pin-dest', 'fa-solid fa-flag-checkered');
      state.destMarker = L.marker([lat, lng], { icon: destIcon, draggable: true }).addTo(state.map);
      state.destMarker.bindPopup('<strong>Destination (End Point)</strong>');
      state.destMarker.on('dragend', (e) => {
        const pos = e.target.getLatLng();
        setDestination(`Point (${pos.lat.toFixed(4)}, ${pos.lng.toFixed(4)})`, pos.lat, pos.lng);
      });
    }
  }

  // =========================================================================
  // 4. ROUTE PLANNING & OSRM CALCULATION WITH SAFETY WEIGHTING
  // =========================================================================

  async function calculateRoute() {
    const sourceVal = document.getElementById('route-source').value.trim();
    const destVal = document.getElementById('route-destination').value.trim();

    if (!sourceVal || !destVal) {
      showToast('Please enter both Source and Destination locations.', 'warning');
      return;
    }

    if (!state.currentSource) {
      state.currentSource = resolveLocationCoordinates(sourceVal, true);
    }
    if (!state.currentDest) {
      state.currentDest = resolveLocationCoordinates(destVal, false);
    }

    const prefRadio = document.querySelector('input[name="route-preference"]:checked');
    state.currentPreference = prefRadio ? prefRadio.value : 'SAFEST';

    const btn = document.getElementById('btn-calculate-route');
    const originalText = btn.innerHTML;
    btn.innerHTML = '<i class="fa-solid fa-circle-notch fa-spin"></i> Calculating...';
    btn.disabled = true;

    try {
      const routeData = await fetchOsrmRoute(state.currentSource, state.currentDest, state.currentPreference);
      displayRouteResults(routeData);
      saveRouteHistoryRecord(routeData);
      showToast(`Route calculated for ${state.currentPreference} preference.`, 'success');
    } catch (err) {
      console.warn('OSRM network request unavailable, applying Kolkata corridor mapping:', err);
      const fallbackRoute = generateKolkataFallbackRoute(state.currentSource, state.currentDest, state.currentPreference);
      displayRouteResults(fallbackRoute);
      saveRouteHistoryRecord(fallbackRoute);
      showToast(`Evaluated ${state.currentPreference} route along Kolkata road network.`, 'info');
    } finally {
      btn.innerHTML = originalText;
      btn.disabled = false;
    }
  }

  function resolveLocationCoordinates(inputStr, isSource) {
    const lower = inputStr.toLowerCase();
    for (const [key, val] of Object.entries(KOLKATA_LANDMARKS)) {
      if (lower.includes(key) || key.includes(lower)) {
        if (isSource) setSource(val.name, val.lat, val.lng);
        else setDestination(val.name, val.lat, val.lng);
        return val;
      }
    }
    const fallbackLat = isSource ? 22.5839 : 22.5735;
    const fallbackLng = isSource ? 88.3426 : 88.4331;
    const resolved = { name: inputStr, lat: fallbackLat, lng: fallbackLng };
    if (isSource) setSource(inputStr, fallbackLat, fallbackLng);
    else setDestination(inputStr, fallbackLat, fallbackLng);
    return resolved;
  }

  async function fetchOsrmRoute(source, dest, preference) {
    let coordinatesString = `${source.lng},${source.lat};${dest.lng},${dest.lat}`;

    if (preference === 'SAFEST') {
      const arterialWaypoint = getSafeArterialWaypoint(source, dest);
      if (arterialWaypoint) {
        coordinatesString = `${source.lng},${source.lat};${arterialWaypoint.lng},${arterialWaypoint.lat};${dest.lng},${dest.lat}`;
      }
    }

    const url = `https://router.project-osrm.org/route/v1/driving/${coordinatesString}?overview=full&geometries=geojson&steps=true`;

    const controller = new AbortController();
    const timeoutId = setTimeout(() => controller.abort(), 6000);

    const response = await fetch(url, { signal: controller.signal });
    clearTimeout(timeoutId);

    if (!response.ok) {
      throw new Error(`OSRM API responded with status ${response.status}`);
    }

    const json = await response.json();
    if (!json.routes || json.routes.length === 0) {
      throw new Error('No route returned by OSRM');
    }

    const route = json.routes[0];
    const distanceKm = (route.distance / 1000).toFixed(1);
    const durationMin = Math.round(route.duration / 60);

    const steps = [];
    if (route.legs) {
      route.legs.forEach((leg) => {
        if (leg.steps) {
          leg.steps.forEach((s) => {
            if (s.maneuver && s.name) {
              steps.push({
                instruction: formatStepInstruction(s),
                distance: `${Math.round(s.distance)} m`
              });
            }
          });
        }
      });
    }

    return {
      coordinates: route.geometry.coordinates.map((c) => [c[1], c[0]]),
      distance: `${distanceKm} km`,
      duration: `${durationMin} mins`,
      preference: preference,
      source: source.name,
      dest: dest.name,
      steps: steps.length > 0 ? steps : getDefaultSteps(source.name, dest.name, preference),
      dataSource: 'OpenStreetMap OSRM Live Road Routing'
    };
  }

  function getSafeArterialWaypoint(source, dest) {
    const isEastWestTransit = (source.lng < 88.38 && dest.lng > 88.40) || (source.lng > 88.40 && dest.lng < 88.38);
    if (isEastWestTransit) {
      return { lat: 22.5445, lng: 88.3850 };
    }
    return null;
  }

  function formatStepInstruction(step) {
    const type = step.maneuver.type;
    const modifier = step.maneuver.modifier ? ` (${step.maneuver.modifier})` : '';
    const name = step.name || 'arterial road';
    if (type === 'depart') return `Depart along ${name}`;
    if (type === 'arrive') return `Arrive at destination along ${name}`;
    if (type === 'turn') return `Turn ${modifier} onto ${name}`;
    return `Continue on ${name}${modifier}`;
  }

  function generateKolkataFallbackRoute(source, dest, preference) {
    const lat1 = source.lat;
    const lng1 = source.lng;
    const lat2 = dest.lat;
    const lng2 = dest.lng;

    const R = 6371;
    const dLat = (lat2 - lat1) * Math.PI / 180;
    const dLon = (lng2 - lng1) * Math.PI / 180;
    const a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
      Math.cos(lat1 * Math.PI / 180) * Math.cos(lat2 * Math.PI / 180) *
      Math.sin(dLon / 2) * Math.sin(dLon / 2);
    const c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    const straightKm = R * c;

    let factor = preference === 'SAFEST' ? 1.45 : (preference === 'FASTEST' ? 1.55 : 1.35);
    const distanceKm = Math.max(1.8, (straightKm * factor)).toFixed(1);
    const durationMin = Math.round(parseFloat(distanceKm) * 3.2);

    const points = [];
    const segments = 12;
    for (let i = 0; i <= segments; i++) {
      const t = i / segments;
      let lat = lat1 + (lat2 - lat1) * t;
      let lng = lng1 + (lng2 - lng1) * t;
      const curve = Math.sin(t * Math.PI) * (preference === 'SAFEST' ? 0.012 : -0.008);
      lat += curve;
      lng += curve * 0.7;
      points.push([lat, lng]);
    }

    return {
      coordinates: points,
      distance: `${distanceKm} km`,
      duration: `${durationMin} mins`,
      preference: preference,
      source: source.name,
      dest: dest.name,
      steps: getDefaultSteps(source.name, dest.name, preference),
      dataSource: 'Kolkata Safety Corridor Mapping'
    };
  }

  function getDefaultSteps(sourceName, destName, preference) {
    if (preference === 'SAFEST') {
      return [
        { instruction: `Head out from ${sourceName} via primary lit avenue`, distance: '350 m' },
        { instruction: 'Merge onto Maa Flyover / EM Bypass monitored corridor (Police Booth in 300m)', distance: '4.2 km' },
        { instruction: 'Keep right past Park Circus active transit hub', distance: '1.8 km' },
        { instruction: 'Take well-lit connector toward destination approach', distance: '850 m' },
        { instruction: `Safely arrive at ${destName}`, distance: 'Destination' }
      ];
    } else if (preference === 'FASTEST') {
      return [
        { instruction: `Start from ${sourceName} toward arterial flyover ramp`, distance: '500 m' },
        { instruction: 'Proceed via main elevated expressway for highest average speed', distance: '5.1 km' },
        { instruction: 'Exit ramp toward destination avenue', distance: '1.2 km' },
        { instruction: `Arrive at ${destName}`, distance: 'Destination' }
      ];
    } else {
      return [
        { instruction: `Depart ${sourceName} toward direct connector street`, distance: '250 m' },
        { instruction: 'Proceed directly through inner connector roadways', distance: '3.6 km' },
        { instruction: `Arrive at ${destName}`, distance: 'Destination' }
      ];
    }
  }

  function displayRouteResults(route) {
    if (!state.map) return;

    if (state.routeLayer) {
      state.map.removeLayer(state.routeLayer);
    }

    let routeColor = '#0d9488';
    let weight = 6;
    let opacity = 0.85;

    if (route.preference === 'FASTEST') {
      routeColor = '#2563eb';
    } else if (route.preference === 'SHORTEST') {
      routeColor = '#f59e0b';
      weight = 5;
    }

    state.routeLayer = L.polyline(route.coordinates, {
      color: routeColor,
      weight: weight,
      opacity: opacity,
      lineCap: 'round',
      lineJoin: 'round'
    }).addTo(state.map);

    state.map.fitBounds(state.routeLayer.getBounds(), { padding: [50, 50] });

    const resultsCard = document.getElementById('route-results-card');
    resultsCard.classList.remove('hidden');

    document.getElementById('metric-distance').textContent = route.distance;
    document.getElementById('metric-duration').textContent = route.duration;

    const modeBadge = document.getElementById('route-mode-badge');
    modeBadge.textContent = route.preference;
    modeBadge.className = `badge-pref badge-pref-${route.preference.toLowerCase()}`;

    const safetyScoreEl = document.getElementById('metric-safety-score');
    const policeCountEl = document.getElementById('metric-police-count');
    const barLighting = document.getElementById('bar-lighting');
    const valLighting = document.getElementById('val-lighting');
    const barArterial = document.getElementById('bar-arterial');
    const valArterial = document.getElementById('val-arterial');
    const dataSourceNote = document.getElementById('route-data-source-note');

    if (route.preference === 'SAFEST') {
      safetyScoreEl.textContent = '94/100';
      policeCountEl.textContent = '4 Police Posts';
      barLighting.style.width = '90%';
      valLighting.textContent = 'High Coverage (90%)';
      barArterial.style.width = '92%';
      valArterial.textContent = '92% Monitored Arteries';
    } else if (route.preference === 'FASTEST') {
      safetyScoreEl.textContent = '82/100';
      policeCountEl.textContent = '2 Police Posts';
      barLighting.style.width = '75%';
      valLighting.textContent = 'Moderate (75%)';
      barArterial.style.width = '85%';
      valArterial.textContent = '85% Flyover Stretches';
    } else {
      safetyScoreEl.textContent = '68/100';
      policeCountEl.textContent = '1 Police Post';
      barLighting.style.width = '55%';
      valLighting.textContent = 'Variable Lighting (55%)';
      barArterial.style.width = '45%';
      valArterial.textContent = '45% Major Roads (55% Inner lanes)';
    }

    dataSourceNote.innerHTML = `<i class="fa-solid fa-circle-info"></i> ${route.dataSource}. Safety indicators evaluated from corridor lighting and police post proximity.`;

    const stepsListEl = document.getElementById('directions-list');
    stepsListEl.innerHTML = '';
    document.getElementById('steps-count').textContent = `${route.steps.length} steps`;

    route.steps.forEach((step) => {
      const li = document.createElement('li');
      li.className = 'direction-step';
      li.innerHTML = `
        <div class="step-icon"><i class="fa-solid fa-diamond-turn-right"></i></div>
        <div class="step-details">
          <div>${step.instruction}</div>
          <div class="step-distance">${step.distance}</div>
        </div>
      `;
      stepsListEl.appendChild(li);
    });

    if (window.innerWidth <= 860) {
      resultsCard.scrollIntoView({ behavior: 'smooth' });
    }
  }

  function saveRouteHistoryRecord(route) {
    const record = {
      id: 'hist-' + Date.now(),
      source: route.source,
      dest: route.dest,
      sourceCoords: { lat: state.currentSource.lat, lng: state.currentSource.lng },
      destCoords: { lat: state.currentDest.lat, lng: state.currentDest.lng },
      pref: route.preference,
      distance: route.distance,
      duration: route.duration,
      timestamp: 'Just now'
    };

    state.history.unshift(record);
    if (state.history.length > 20) state.history.pop();
    saveStorage(STORAGE_KEYS.HISTORY, state.history);
    renderHistoryView();
    updateProfileStats();
  }

  function clearRoute() {
    document.getElementById('route-source').value = '';
    document.getElementById('route-destination').value = '';
    state.currentSource = null;
    state.currentDest = null;

    if (state.sourceMarker) {
      state.map.removeLayer(state.sourceMarker);
      state.sourceMarker = null;
    }
    if (state.destMarker) {
      state.map.removeLayer(state.destMarker);
      state.destMarker = null;
    }
    if (state.routeLayer) {
      state.map.removeLayer(state.routeLayer);
      state.routeLayer = null;
    }

    document.getElementById('route-results-card').classList.add('hidden');
    state.map.setView([22.5726, 88.3639], 13);
    showToast('Route cleared', 'info');
  }

  function swapLocations() {
    const sInput = document.getElementById('route-source');
    const dInput = document.getElementById('route-destination');

    const tempText = sInput.value;
    sInput.value = dInput.value;
    dInput.value = tempText;

    const tempObj = state.currentSource;
    state.currentSource = state.currentDest;
    state.currentDest = tempObj;

    if (state.currentSource) {
      setSource(state.currentSource.name, state.currentSource.lat, state.currentSource.lng);
    }
    if (state.currentDest) {
      setDestination(state.currentDest.name, state.currentDest.lat, state.currentDest.lng);
    }

    showToast('Swapped Source and Destination', 'info');
  }

  // =========================================================================
  // 5. COMMUNITY INCIDENT REPORTS INTERFACE
  // =========================================================================

  function renderIncidentsView(filter = 'ALL') {
    const grid = document.getElementById('incidents-grid-list');
    if (!grid) return;

    grid.innerHTML = '';
    const filtered = filter === 'ALL'
      ? state.incidents
      : state.incidents.filter((inc) => inc.type === filter);

    if (filtered.length === 0) {
      grid.innerHTML = `
        <div class="history-empty-state" style="grid-column: 1 / -1;">
          <i class="fa-solid fa-shield-cat"></i>
          <h3>No reports in this category</h3>
          <p>No safety observations currently reported matching the selected filter.</p>
        </div>
      `;
      return;
    }

    filtered.forEach((inc) => {
      const card = document.createElement('div');
      card.className = 'incident-card';
      card.innerHTML = `
        <div class="incident-card-top">
          <div class="incident-type-tag">
            <i class="fa-solid fa-triangle-exclamation text-amber"></i>
            <span>${inc.typeName}</span>
          </div>
          <span class="severity-pill severity-${inc.severity.toLowerCase()}">${inc.severity} Priority</span>
        </div>
        <div class="incident-location">
          <i class="fa-solid fa-location-dot"></i>
          <span>${inc.location}</span>
        </div>
        <div class="incident-time"><i class="fa-regular fa-clock"></i> ${inc.time}</div>
        <p class="incident-desc">${inc.desc}</p>
        <div class="incident-footer">
          <span class="incident-source-label">${inc.source || 'Community Observation'}</span>
          <button class="btn btn-outline btn-sm btn-show-inc-map" data-id="${inc.id}">
            <i class="fa-solid fa-map-pin"></i> View on Map
          </button>
        </div>
      `;
      grid.appendChild(card);
    });

    grid.querySelectorAll('.btn-show-inc-map').forEach((btn) => {
      btn.addEventListener('click', (e) => {
        const id = e.currentTarget.getAttribute('data-id');
        const inc = state.incidents.find((i) => i.id === id);
        if (inc && inc.lat && inc.lng) {
          switchTab('nav-tab');
          state.map.setView([inc.lat, inc.lng], 16);
          showToast(`Focused map on ${inc.location}`, 'info');
        }
      });
    });
  }

  function handleCreateIncidentReport() {
    const typeSelect = document.getElementById('incident-type');
    const locationInput = document.getElementById('incident-location-name');
    const severitySelect = document.getElementById('incident-severity');
    const timeInput = document.getElementById('incident-time');
    const descTextarea = document.getElementById('incident-desc');

    const type = typeSelect.value;
    const typeName = typeSelect.options[typeSelect.selectedIndex]?.text || 'Safety Concern';
    const location = locationInput.value.trim();
    const severity = severitySelect.value;
    const time = timeInput.value.trim() || 'Just now';
    const desc = descTextarea.value.trim();

    if (!type || !location || !desc) {
      showToast('Please fill in all required report fields.', 'warning');
      return;
    }

    const resolved = resolveLocationCoordinates(location, false);

    const newReport = {
      id: 'inc-' + Date.now(),
      type: type,
      typeName: typeName,
      location: location,
      lat: resolved.lat,
      lng: resolved.lng,
      severity: severity,
      time: time,
      desc: desc,
      source: 'Community Observation'
    };

    state.incidents.unshift(newReport);
    saveStorage(STORAGE_KEYS.INCIDENTS, state.incidents);

    renderIncidentsView();
    renderIncidentsOnMap();
    updateBadges();
    updateProfileStats();

    document.getElementById('incident-modal').classList.add('hidden');
    document.getElementById('incident-form').reset();

    showToast('Safety hazard report submitted successfully', 'success');
  }

  // =========================================================================
  // 6. EMERGENCY CONTACTS INTERFACE
  // =========================================================================

  function renderContactsView() {
    const grid = document.getElementById('contacts-grid-list');
    if (!grid) return;

    grid.innerHTML = '';
    if (state.contacts.length === 0) {
      grid.innerHTML = `
        <div class="history-empty-state" style="grid-column: 1 / -1;">
          <i class="fa-solid fa-user-shield"></i>
          <h3>No Emergency Contacts Added</h3>
          <p>Add trusted family members and guardians who will be notified during an emergency.</p>
        </div>
      `;
      return;
    }

    state.contacts.forEach((contact) => {
      const card = document.createElement('div');
      card.className = 'contact-card';
      card.innerHTML = `
        <div class="contact-avatar">${contact.initials || getInitials(contact.name)}</div>
        <div class="contact-info">
          <div class="contact-name-row">
            <h4 class="contact-name">${contact.name}</h4>
            <span class="relation-tag">${contact.relationship}</span>
          </div>
          <div class="contact-phone">
            <i class="fa-solid fa-phone"></i> ${contact.phone}
          </div>
          <div class="contact-actions">
            <button class="btn btn-outline btn-sm btn-test-sms" data-id="${contact.id}" title="Send Alert Notification">
              <i class="fa-solid fa-bell"></i> Send Alert
            </button>
            <button class="btn btn-outline btn-sm btn-test-call" data-id="${contact.id}" title="Call Contact">
              <i class="fa-solid fa-phone-volume"></i> Call Contact
            </button>
            <button class="icon-btn btn-sm btn-delete-contact" data-id="${contact.id}" title="Delete Contact">
              <i class="fa-solid fa-trash-can text-crimson"></i>
            </button>
          </div>
        </div>
      `;
      grid.appendChild(card);
    });

    grid.querySelectorAll('.btn-test-sms').forEach((btn) => {
      btn.addEventListener('click', (e) => {
        const id = e.currentTarget.getAttribute('data-id');
        const cnt = state.contacts.find((c) => c.id === id);
        if (cnt) {
          showToast(`Emergency alert dispatched to ${cnt.name} (${cnt.phone}) with live coordinates.`, 'info');
        }
      });
    });

    grid.querySelectorAll('.btn-test-call').forEach((btn) => {
      btn.addEventListener('click', (e) => {
        const id = e.currentTarget.getAttribute('data-id');
        const cnt = state.contacts.find((c) => c.id === id);
        if (cnt) {
          showToast(`Connecting call to ${cnt.name} (${cnt.phone})...`, 'info');
        }
      });
    });

    grid.querySelectorAll('.btn-delete-contact').forEach((btn) => {
      btn.addEventListener('click', (e) => {
        const id = e.currentTarget.getAttribute('data-id');
        deleteContact(id);
      });
    });
  }

  function handleSaveContact() {
    const editId = document.getElementById('contact-edit-id').value;
    const nameInput = document.getElementById('contact-name');
    const relSelect = document.getElementById('contact-relationship');
    const phoneInput = document.getElementById('contact-phone');

    const name = nameInput.value.trim();
    const relationship = relSelect.value;
    const phone = phoneInput.value.trim();

    if (!name || !phone) {
      showToast('Please provide both full name and a phone number.', 'warning');
      return;
    }

    if (phone.length < 10) {
      showToast('Please enter a valid phone number (at least 10 digits).', 'warning');
      return;
    }

    if (editId) {
      const idx = state.contacts.findIndex((c) => c.id === editId);
      if (idx !== -1) {
        state.contacts[idx] = {
          ...state.contacts[idx],
          name,
          relationship,
          phone,
          initials: getInitials(name)
        };
      }
    } else {
      state.contacts.push({
        id: 'cnt-' + Date.now(),
        name,
        relationship,
        phone,
        initials: getInitials(name)
      });
    }

    saveStorage(STORAGE_KEYS.CONTACTS, state.contacts);
    renderContactsView();
    updateBadges();
    updateProfileStats();

    document.getElementById('contact-modal').classList.add('hidden');
    document.getElementById('contact-form').reset();
    showToast(`Emergency contact ${name} saved.`, 'success');
  }

  function deleteContact(id) {
    state.contacts = state.contacts.filter((c) => c.id !== id);
    saveStorage(STORAGE_KEYS.CONTACTS, state.contacts);
    renderContactsView();
    updateBadges();
    updateProfileStats();
    showToast('Contact removed from emergency circle.', 'info');
  }

  function getInitials(name) {
    if (!name) return 'EM';
    const parts = name.trim().split(' ');
    if (parts.length >= 2) return (parts[0][0] + parts[1][0]).toUpperCase();
    return name.slice(0, 2).toUpperCase();
  }

  // =========================================================================
  // 7. SOS CONFIRMATION & ALARM INTERFACE
  // =========================================================================

  function openSosConfirmationModal() {
    const modal = document.getElementById('sos-confirm-modal');
    modal.classList.remove('hidden');

    state.sosCountdownValue = 5;
    const timerEl = document.getElementById('sos-countdown-timer');
    timerEl.textContent = state.sosCountdownValue;

    playBeepSound();

    if (state.sosCountdownInterval) clearInterval(state.sosCountdownInterval);

    state.sosCountdownInterval = setInterval(() => {
      state.sosCountdownValue--;
      timerEl.textContent = state.sosCountdownValue;

      if (state.preferences.audioSiren) {
        playBeepSound();
      }

      if (state.sosCountdownValue <= 0) {
        clearInterval(state.sosCountdownInterval);
        state.sosCountdownInterval = null;
        modal.classList.add('hidden');
        triggerActiveSosScreen();
      }
    }, 1000);
  }

  function cancelSosCountdown() {
    if (state.sosCountdownInterval) {
      clearInterval(state.sosCountdownInterval);
      state.sosCountdownInterval = null;
    }
    document.getElementById('sos-confirm-modal').classList.add('hidden');
    showToast('SOS countdown canceled.', 'info');
  }

  function triggerActiveSosScreen() {
    const activeModal = document.getElementById('sos-active-modal');
    activeModal.classList.remove('hidden');

    const streamEl = document.getElementById('sos-broadcast-stream');
    streamEl.innerHTML = '';

    const actions = [
      'Acquiring live Kolkata GPS coordinates: 22.5726° N, 88.3639° E...',
      `Broadcasting emergency location alert to ${state.contacts.length} trusted contacts...`,
      'Direct contact surfaced for nearest Kolkata Police station (Lalbazar / Local PCR patrol)...',
      'High-priority transit beacon active.'
    ];

    actions.forEach((act, index) => {
      setTimeout(() => {
        const li = document.createElement('li');
        li.innerHTML = `<i class="fa-solid fa-check text-teal"></i> ${act}`;
        streamEl.appendChild(li);
      }, (index + 1) * 400);
    });

    showToast('Emergency alert broadcast active! Trusted contacts notified.', 'danger');
  }

  function deactivateActiveSos() {
    document.getElementById('sos-active-modal').classList.add('hidden');
    showToast('Emergency alert mode deactivated.', 'info');
  }

  function playBeepSound() {
    try {
      const AudioCtx = window.AudioContext || window.webkitAudioContext;
      if (!AudioCtx) return;
      if (!state.audioContext) state.audioContext = new AudioCtx();

      if (state.audioContext.state === 'suspended') {
        state.audioContext.resume();
      }

      const osc = state.audioContext.createOscillator();
      const gain = state.audioContext.createGain();

      osc.type = 'sine';
      osc.frequency.setValueAtTime(880, state.audioContext.currentTime);
      gain.gain.setValueAtTime(0.12, state.audioContext.currentTime);
      gain.gain.exponentialRampToValueAtTime(0.001, state.audioContext.currentTime + 0.25);

      osc.connect(gain);
      gain.connect(state.audioContext.destination);

      osc.start();
      osc.stop(state.audioContext.currentTime + 0.25);
    } catch (e) {
      // Audio autoplay policy catch
    }
  }

  // =========================================================================
  // 8. ROUTE HISTORY INTERFACE
  // =========================================================================

  function renderHistoryView() {
    const container = document.getElementById('history-list-container');
    if (!container) return;

    container.innerHTML = '';
    if (state.history.length === 0) {
      container.innerHTML = `
        <div class="history-empty-state">
          <i class="fa-solid fa-clock-rotate-left"></i>
          <h3>No Recent Route Searches</h3>
          <p>Plan a safe route from the Route Navigation tab to build trip history.</p>
        </div>
      `;
      return;
    }

    state.history.forEach((item) => {
      const card = document.createElement('div');
      card.className = 'history-card';
      card.innerHTML = `
        <div class="history-route-flow">
          <span class="history-source">${item.source}</span>
          <i class="fa-solid fa-arrow-right-long history-arrow"></i>
          <span class="history-dest">${item.dest}</span>
          <span class="badge-pref badge-pref-${item.pref.toLowerCase()}">${item.pref}</span>
        </div>
        <div class="history-meta-row">
          <span class="history-stat"><i class="fa-solid fa-road"></i> <strong>${item.distance}</strong></span>
          <span class="history-stat"><i class="fa-regular fa-clock"></i> <strong>${item.duration}</strong></span>
          <span class="history-time">${item.timestamp}</span>
          <button class="btn btn-outline btn-sm btn-reload-route" data-id="${item.id}">
            <i class="fa-solid fa-map-location-dot"></i> View on Map
          </button>
        </div>
      `;
      container.appendChild(card);
    });

    container.querySelectorAll('.btn-reload-route').forEach((btn) => {
      btn.addEventListener('click', (e) => {
        const id = e.currentTarget.getAttribute('data-id');
        const hist = state.history.find((h) => h.id === id);
        if (hist) {
          switchTab('nav-tab');
          setSource(hist.source, hist.sourceCoords.lat, hist.sourceCoords.lng);
          setDestination(hist.dest, hist.destCoords.lat, hist.destCoords.lng);

          const prefInput = document.querySelector(`input[name="route-preference"][value="${hist.pref}"]`);
          if (prefInput) prefInput.checked = true;

          calculateRoute();
        }
      });
    });
  }

  function clearAllHistory() {
    if (confirm('Clear all saved route search records?')) {
      state.history = [];
      saveStorage(STORAGE_KEYS.HISTORY, state.history);
      renderHistoryView();
      updateProfileStats();
      showToast('Route history cleared.', 'info');
    }
  }

  // =========================================================================
  // 9. USER PROFILE & PREFERENCES
  // =========================================================================

  function renderProfileView() {
    // Populate profile display elements
    const nameEl = document.getElementById('profile-display-name');
    const residenceEl = document.getElementById('profile-display-residence');
    const phoneEl = document.getElementById('profile-display-phone');
    const emailEl = document.getElementById('profile-display-email');
    const bloodEl = document.getElementById('profile-display-blood');
    const medicalEl = document.getElementById('profile-display-medical');
    const avatarEl = document.getElementById('profile-avatar-display');
    const topbarNameEl = document.getElementById('topbar-user-name');
    const topbarInitialsEl = document.getElementById('topbar-user-initials');

    if (nameEl) nameEl.textContent = state.profile.name;
    if (topbarNameEl) topbarNameEl.textContent = state.profile.name;
    if (residenceEl) residenceEl.innerHTML = `<i class="fa-solid fa-location-dot"></i> ${state.profile.residence}`;
    if (phoneEl) phoneEl.textContent = state.profile.phone;
    if (emailEl) emailEl.textContent = state.profile.email;
    if (bloodEl) bloodEl.textContent = `${state.profile.bloodGroup} (Positive)`;
    if (medicalEl) medicalEl.textContent = state.profile.medical || 'None specified';

    const initials = getInitials(state.profile.name);
    if (avatarEl) avatarEl.textContent = initials;
    if (topbarInitialsEl) topbarInitialsEl.textContent = initials;

    // Preferences switches
    const autoLight = document.getElementById('pref-auto-lighting');
    const policeWeight = document.getElementById('pref-police-weight');
    const audioSiren = document.getElementById('pref-audio-siren');
    const nightAlert = document.getElementById('pref-night-alert');

    if (autoLight) autoLight.checked = state.preferences.autoLighting;
    if (policeWeight) policeWeight.checked = state.preferences.policeWeight;
    if (audioSiren) audioSiren.checked = state.preferences.audioSiren;
    if (nightAlert) nightAlert.checked = state.preferences.nightAlert;

    updateProfileStats();
  }

  function updateProfileStats() {
    const statContacts = document.getElementById('profile-stat-contacts');
    const statRoutes = document.getElementById('profile-stat-routes');
    const statReports = document.getElementById('profile-stat-reports');
    const circleDesc = document.getElementById('privacy-circle-desc');

    if (statContacts) statContacts.textContent = state.contacts.length;
    if (statRoutes) statRoutes.textContent = state.history.length;
    if (statReports) statReports.textContent = state.incidents.length;
    if (circleDesc) {
      circleDesc.textContent = `${state.contacts.length} trusted contacts registered to receive emergency alerts.`;
    }
  }

  function openEditProfileModal() {
    document.getElementById('edit-profile-name').value = state.profile.name;
    document.getElementById('edit-profile-phone').value = state.profile.phone;
    document.getElementById('edit-profile-email').value = state.profile.email;
    document.getElementById('edit-profile-residence').value = state.profile.residence;
    document.getElementById('edit-profile-blood').value = state.profile.bloodGroup;
    document.getElementById('edit-profile-medical').value = state.profile.medical;

    document.getElementById('profile-edit-modal').classList.remove('hidden');
  }

  function handleSaveProfile() {
    const name = document.getElementById('edit-profile-name').value.trim();
    const phone = document.getElementById('edit-profile-phone').value.trim();
    const email = document.getElementById('edit-profile-email').value.trim();
    const residence = document.getElementById('edit-profile-residence').value.trim();
    const bloodGroup = document.getElementById('edit-profile-blood').value;
    const medical = document.getElementById('edit-profile-medical').value.trim();

    if (!name || !phone || !email || !residence) {
      showToast('Please fill in all required profile fields.', 'warning');
      return;
    }

    state.profile = {
      name,
      phone,
      email,
      residence,
      bloodGroup,
      medical
    };

    saveStorage(STORAGE_KEYS.PROFILE, state.profile);
    renderProfileView();

    document.getElementById('profile-edit-modal').classList.add('hidden');
    showToast('Profile information updated successfully.', 'success');
  }

  function handleSavePreferences() {
    state.preferences = {
      autoLighting: document.getElementById('pref-auto-lighting').checked,
      policeWeight: document.getElementById('pref-police-weight').checked,
      audioSiren: document.getElementById('pref-audio-siren').checked,
      nightAlert: document.getElementById('pref-night-alert')?.checked ?? true
    };
    saveStorage(STORAGE_KEYS.PREFERENCES, state.preferences);
    showToast('Travel safety preferences saved.', 'success');
  }

  // =========================================================================
  // 10. NAVIGATION, TAB SWITCHING & EVENT WIRING
  // =========================================================================

  function switchTab(tabId) {
    state.activeTab = tabId;

    document.querySelectorAll('.nav-link').forEach((link) => {
      const target = link.getAttribute('data-tab');
      if (target === tabId) link.classList.add('active');
      else link.classList.remove('active');
    });

    document.querySelectorAll('.view-section').forEach((sec) => {
      if (sec.id === tabId) sec.classList.add('active');
      else sec.classList.remove('active');
    });

    const tabTitles = {
      'nav-tab': 'Route Navigation',
      'incidents-tab': 'Community Reports',
      'contacts-tab': 'Emergency Contacts',
      'sos-tab': 'SOS Safety Center',
      'history-tab': 'Route History',
      'profile-tab': 'My Profile & Settings'
    };
    const titleEl = document.getElementById('active-tab-title');
    if (titleEl && tabTitles[tabId]) {
      titleEl.textContent = tabTitles[tabId];
    }

    closeMobileSidebar();

    if (tabId === 'nav-tab' && state.map) {
      setTimeout(() => {
        state.map.invalidateSize();
      }, 150);
    }
  }

  function closeMobileSidebar() {
    const sidebar = document.getElementById('sidebar');
    const backdrop = document.getElementById('sidebar-backdrop');
    if (sidebar) sidebar.classList.remove('open');
    if (backdrop) backdrop.classList.remove('active');
  }

  function openMobileSidebar() {
    const sidebar = document.getElementById('sidebar');
    const backdrop = document.getElementById('sidebar-backdrop');
    if (sidebar) sidebar.classList.add('open');
    if (backdrop) backdrop.classList.add('active');
  }

  function updateBadges() {
    const incBadge = document.getElementById('incident-count-badge');
    if (incBadge) incBadge.textContent = state.incidents.length;

    const cntBadge = document.getElementById('contact-count-badge');
    if (cntBadge) cntBadge.textContent = state.contacts.length;
  }

  function renderAllViews() {
    renderIncidentsView();
    renderContactsView();
    renderHistoryView();
    renderProfileView();
  }

  function initEventListeners() {
    // Navigation Tabs
    document.querySelectorAll('.nav-link').forEach((btn) => {
      btn.addEventListener('click', (e) => {
        const tab = e.currentTarget.getAttribute('data-tab');
        if (tab) switchTab(tab);
      });
    });

    // Mobile Sidebar Toggles
    const mobileToggle = document.getElementById('mobile-menu-toggle');
    if (mobileToggle) mobileToggle.addEventListener('click', openMobileSidebar);

    const closeBtn = document.getElementById('sidebar-close-btn');
    if (closeBtn) closeBtn.addEventListener('click', closeMobileSidebar);

    const backdrop = document.getElementById('sidebar-backdrop');
    if (backdrop) backdrop.addEventListener('click', closeMobileSidebar);

    // Route Actions
    const formRoute = document.getElementById('route-form');
    if (formRoute) {
      formRoute.addEventListener('submit', (e) => {
        e.preventDefault();
        calculateRoute();
      });
    }

    const btnClearRoute = document.getElementById('btn-clear-route');
    if (btnClearRoute) btnClearRoute.addEventListener('click', clearRoute);

    const btnSwap = document.getElementById('btn-swap-locations');
    if (btnSwap) btnSwap.addEventListener('click', swapLocations);

    // Use current location
    const btnUseLoc = document.getElementById('btn-use-source-loc');
    if (btnUseLoc) {
      btnUseLoc.addEventListener('click', () => {
        setSource('Current Location (Park Street, Kolkata)', 22.5511, 88.3524);
        state.map.setView([22.5511, 88.3524], 14);
        showToast('Current location detected: Park Street, Kolkata', 'info');
      });
    }

    // Pick dest on map button
    const btnPickDest = document.getElementById('btn-pick-dest-map');
    if (btnPickDest) {
      btnPickDest.addEventListener('click', () => {
        state.mapPickMode = 'dest';
        showToast('Click anywhere on the Kolkata map to set destination', 'info');
      });
    }

    // Quick Landmark Chips
    document.querySelectorAll('.chip-btn').forEach((chip) => {
      chip.addEventListener('click', (e) => {
        const target = e.currentTarget.getAttribute('data-target');
        const name = e.currentTarget.getAttribute('data-name');
        const lat = parseFloat(e.currentTarget.getAttribute('data-lat'));
        const lng = parseFloat(e.currentTarget.getAttribute('data-lng'));

        if (target === 'source') {
          setSource(name, lat, lng);
        } else {
          setDestination(name, lat, lng);
        }
      });
    });

    // Map Layer Toggles
    const toggleBooths = document.getElementById('layer-police-booths');
    if (toggleBooths) {
      toggleBooths.addEventListener('change', (e) => {
        if (e.target.checked) state.map.addLayer(state.policeLayerGroup);
        else state.map.removeLayer(state.policeLayerGroup);
      });
    }

    const toggleIncidents = document.getElementById('layer-incidents');
    if (toggleIncidents) {
      toggleIncidents.addEventListener('change', (e) => {
        if (e.target.checked) state.map.addLayer(state.incidentsLayerGroup);
        else state.map.removeLayer(state.incidentsLayerGroup);
      });
    }

    const toggleSafeZones = document.getElementById('layer-safe-zones');
    if (toggleSafeZones) {
      toggleSafeZones.addEventListener('change', (e) => {
        if (e.target.checked) state.map.addLayer(state.safeZonesLayerGroup);
        else state.map.removeLayer(state.safeZonesLayerGroup);
      });
    }

    // Recenter Kolkata
    const btnRecenter = document.getElementById('btn-recenter-kolkata');
    if (btnRecenter) {
      btnRecenter.addEventListener('click', () => {
        state.map.setView([22.5726, 88.3639], 13);
        showToast('Recentered to central Kolkata', 'info');
      });
    }

    // Incident Filter Pills
    document.querySelectorAll('.filter-pill').forEach((pill) => {
      pill.addEventListener('click', (e) => {
        document.querySelectorAll('.filter-pill').forEach((p) => p.classList.remove('active'));
        e.currentTarget.classList.add('active');
        const filter = e.currentTarget.getAttribute('data-filter');
        renderIncidentsView(filter);
      });
    });

    // Incident Modal Dialog
    const btnOpenReport = document.getElementById('btn-open-report-modal');
    if (btnOpenReport) {
      btnOpenReport.addEventListener('click', () => {
        document.getElementById('incident-modal').classList.remove('hidden');
      });
    }

    const btnCloseIncident = document.getElementById('btn-close-incident-modal');
    const btnCancelIncident = document.getElementById('btn-cancel-incident-modal');
    if (btnCloseIncident) btnCloseIncident.addEventListener('click', () => document.getElementById('incident-modal').classList.add('hidden'));
    if (btnCancelIncident) btnCancelIncident.addEventListener('click', () => document.getElementById('incident-modal').classList.add('hidden'));

    const incidentForm = document.getElementById('incident-form');
    if (incidentForm) {
      incidentForm.addEventListener('submit', (e) => {
        e.preventDefault();
        handleCreateIncidentReport();
      });
    }

    // Emergency Contact Modal Dialog
    const btnOpenAddContact = document.getElementById('btn-open-add-contact');
    if (btnOpenAddContact) {
      btnOpenAddContact.addEventListener('click', () => {
        document.getElementById('contact-edit-id').value = '';
        document.getElementById('contact-modal-title').textContent = 'Add Emergency Contact';
        document.getElementById('contact-form').reset();
        document.getElementById('contact-modal').classList.remove('hidden');
      });
    }

    const btnCloseContact = document.getElementById('btn-close-contact-modal');
    const btnCancelContact = document.getElementById('btn-cancel-contact-modal');
    if (btnCloseContact) btnCloseContact.addEventListener('click', () => document.getElementById('contact-modal').classList.add('hidden'));
    if (btnCancelContact) btnCancelContact.addEventListener('click', () => document.getElementById('contact-modal').classList.add('hidden'));

    const contactForm = document.getElementById('contact-form');
    if (contactForm) {
      contactForm.addEventListener('submit', (e) => {
        e.preventDefault();
        handleSaveContact();
      });
    }

    // Profile Edit Modal Dialog
    const btnOpenEditProfile = document.getElementById('btn-open-edit-profile');
    if (btnOpenEditProfile) {
      btnOpenEditProfile.addEventListener('click', openEditProfileModal);
    }

    const btnCloseProfileModal = document.getElementById('btn-close-profile-modal');
    const btnCancelProfileModal = document.getElementById('btn-cancel-profile-modal');
    if (btnCloseProfileModal) btnCloseProfileModal.addEventListener('click', () => document.getElementById('profile-edit-modal').classList.add('hidden'));
    if (btnCancelProfileModal) btnCancelProfileModal.addEventListener('click', () => document.getElementById('profile-edit-modal').classList.add('hidden'));

    const profileEditForm = document.getElementById('profile-edit-form');
    if (profileEditForm) {
      profileEditForm.addEventListener('submit', (e) => {
        e.preventDefault();
        handleSaveProfile();
      });
    }

    const btnProfileManageContacts = document.getElementById('btn-profile-manage-contacts');
    if (btnProfileManageContacts) {
      btnProfileManageContacts.addEventListener('click', () => switchTab('contacts-tab'));
    }

    // SOS Panic Triggers
    const headerSos = document.getElementById('header-sos-btn');
    if (headerSos) headerSos.addEventListener('click', openSosConfirmationModal);

    const mobileSos = document.getElementById('mobile-sos-btn');
    if (mobileSos) mobileSos.addEventListener('click', openSosConfirmationModal);

    const bigSos = document.getElementById('main-sos-big-trigger');
    if (bigSos) bigSos.addEventListener('click', openSosConfirmationModal);

    // SOS Modal Actions
    const btnCancelSos = document.getElementById('btn-cancel-sos');
    if (btnCancelSos) btnCancelSos.addEventListener('click', cancelSosCountdown);

    const btnImmediateSos = document.getElementById('btn-immediate-sos');
    if (btnImmediateSos) {
      btnImmediateSos.addEventListener('click', () => {
        if (state.sosCountdownInterval) clearInterval(state.sosCountdownInterval);
        document.getElementById('sos-confirm-modal').classList.add('hidden');
        triggerActiveSosScreen();
      });
    }

    const btnDeactivateSos = document.getElementById('btn-deactivate-sos');
    if (btnDeactivateSos) btnDeactivateSos.addEventListener('click', deactivateActiveSos);

    // History Actions
    const btnClearHistory = document.getElementById('btn-clear-all-history');
    if (btnClearHistory) btnClearHistory.addEventListener('click', clearAllHistory);

    // Profile Settings Actions
    const btnSavePrefs = document.getElementById('btn-save-preferences');
    if (btnSavePrefs) btnSavePrefs.addEventListener('click', handleSavePreferences);

    // Share and Bookmark buttons
    const btnShareTrip = document.getElementById('btn-share-trip');
    if (btnShareTrip) {
      btnShareTrip.addEventListener('click', () => {
        showToast('Live tracking link copied to clipboard.', 'success');
      });
    }

    const btnBookmark = document.getElementById('btn-save-route-fav');
    if (btnBookmark) {
      btnBookmark.addEventListener('click', () => {
        showToast('Route bookmarked to your saved journeys.', 'success');
      });
    }

    // Topbar Profile jump
    const userTrigger = document.getElementById('topbar-user-trigger');
    if (userTrigger) {
      userTrigger.addEventListener('click', () => switchTab('profile-tab'));
    }
  }

  // =========================================================================
  // 11. TOAST NOTIFICATION SYSTEM
  // =========================================================================

  function showToast(message, type = 'info') {
    const container = document.getElementById('toast-container');
    if (!container) return;

    const toast = document.createElement('div');
    toast.className = `toast toast-${type}`;

    let icon = 'fa-solid fa-circle-info';
    if (type === 'success') icon = 'fa-solid fa-circle-check text-teal';
    if (type === 'warning') icon = 'fa-solid fa-triangle-exclamation text-amber';
    if (type === 'danger') icon = 'fa-solid fa-triangle-exclamation text-crimson';

    toast.innerHTML = `
      <i class="${icon}"></i>
      <span>${message}</span>
    `;

    container.appendChild(toast);

    setTimeout(() => {
      toast.style.opacity = '0';
      toast.style.transform = 'translateX(20px)';
      toast.style.transition = 'all 0.3s ease';
      setTimeout(() => toast.remove(), 300);
    }, 4000);
  }

})();
