-- Sefer özet görünümü (VIEW)
-- 5 tabloyu birleştirir: trips + trains + stations (kalkış ve varış) + trip_seats + reservations
-- Her sefer için: tren, güzergah, saatler, koltuk doluluğu, satılan bilet sayısı ve toplam gelir
CREATE OR REPLACE VIEW trip_summary_view AS
SELECT
    t.id                                                         AS trip_id,
    tr.name                                                      AS train_name,
    tr.number                                                    AS train_number,
    dep.name                                                     AS departure_station,
    arr.name                                                     AS arrival_station,
    t.departure_time                                             AS departure_time,
    t.arrival_time                                               AS arrival_time,
    t.price                                                      AS ticket_price,
    COUNT(DISTINCT ts.id)                                        AS total_seats,
    COUNT(DISTINCT ts.id) FILTER (WHERE ts.status = 'SOLD')      AS sold_seats,
    COUNT(DISTINCT r.id)  FILTER (WHERE r.status = 'CONFIRMED')  AS confirmed_tickets,
    COALESCE(SUM(r.price) FILTER (WHERE r.status = 'CONFIRMED'), 0) AS revenue
FROM trips t
    JOIN trains tr       ON tr.id = t.train_id
    JOIN stations dep    ON dep.id = t.departure_station_id
    JOIN stations arr    ON arr.id = t.arrival_station_id
    LEFT JOIN trip_seats ts   ON ts.trip_id = t.id
    LEFT JOIN reservations r  ON r.trip_seat_id = ts.id
GROUP BY t.id, tr.name, tr.number, dep.name, arr.name, t.departure_time, t.arrival_time, t.price;
