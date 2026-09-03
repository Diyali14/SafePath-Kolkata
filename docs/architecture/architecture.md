\# SafePath Kolkata Architecture



\## High-Level Architecture



```text

Android Application

&#x20;       |

&#x20;       | REST / WebSocket

&#x20;       v

Spring Boot Backend

&#x20;       |

&#x20;       +------------------+

&#x20;       |                  |

&#x20;       v                  v

PostgreSQL + PostGIS    FastAPI ML Services

&#x20;       |                  |

&#x20;       +--------+---------+

&#x20;                |

&#x20;                v

&#x20;         Safety Engine

&#x20;                |

&#x20;                v

&#x20;       Route Safety Score

