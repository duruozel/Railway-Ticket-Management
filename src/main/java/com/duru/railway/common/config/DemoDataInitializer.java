package com.duru.railway.common.config;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.duru.railway.business.StationService;
import com.duru.railway.business.TrainService;
import com.duru.railway.business.TripService;
import com.duru.railway.dto.StationRequest;
import com.duru.railway.dto.StationResponse;
import com.duru.railway.dto.TrainRequest;
import com.duru.railway.dto.TrainResponse;
import com.duru.railway.dto.TripRequest;

/*
 * Veritabanında hiç istasyon yoksa, siteyi gerçek bir site gibi göstermek için
 * 20 istasyon, 10 tren ve önümüzdeki günler için günde yüzlerce sefer ekler.
 * Veriyi repository'lere doğrudan değil, servisler üzerinden ekler; böylece
 * her seferin koltukları otomatik oluşur ve tüm iş kuralları uygulanır.
 */
@Component
public class DemoDataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoDataInitializer.class);

    // Kaç günlük sefer oluşturulacak (bugün dahil)
    private static final int DAYS = 14;

    // { istasyon adı, şehir }
    private static final String[][] STATIONS = {
            {"Ankara Gar", "Ankara"},
            {"İstanbul Söğütlüçeşme", "İstanbul"},
            {"İstanbul Halkalı", "İstanbul"},
            {"İzmir Basmane", "İzmir"},
            {"Antalya Gar", "Antalya"},
            {"Muğla Gar", "Muğla"},
            {"Denizli Gar", "Denizli"},
            {"Eskişehir Gar", "Eskişehir"},
            {"Bursa Gar", "Bursa"},
            {"Konya Gar", "Konya"},
            {"Kayseri Gar", "Kayseri"},
            {"Sivas Gar", "Sivas"},
            {"Adana Gar", "Adana"},
            {"Mersin Gar", "Mersin"},
            {"Gaziantep Gar", "Gaziantep"},
            {"Diyarbakır Gar", "Diyarbakır"},
            {"Samsun Gar", "Samsun"},
            {"Trabzon Gar", "Trabzon"},
            {"Erzurum Gar", "Erzurum"},
            {"Kars Gar", "Kars"}
    };

    // { tren numarası, tren adı, koltuk sayısı }
    private static final String[][] TRAINS = {
            {"YHT-101", "Boğaziçi YHT", "40"},
            {"YHT-202", "Başkent YHT", "40"},
            {"YHT-303", "Selçuklu YHT", "36"},
            {"EKS-401", "Ege Ekspresi", "32"},
            {"EKS-502", "Akdeniz Ekspresi", "32"},
            {"EKS-603", "Toros Ekspresi", "28"},
            {"EKS-704", "Karadeniz Ekspresi", "28"},
            {"EKS-805", "Doğu Ekspresi", "32"},
            {"EKS-906", "Fırat Ekspresi", "28"},
            {"EKS-107", "Pamukkale Ekspresi", "28"}
    };

    // { kalkış, varış, süre (saat:dakika), fiyat, tren, kalkış saatleri }
    // Her güzergah iki yönlü eklenir (Ankara → İstanbul ve İstanbul → Ankara).
    private static final String[][] ROUTES = {
            {"Ankara Gar", "İstanbul Söğütlüçeşme", "4:20", "650", "YHT-101", "06:00 08:30 11:00 14:15 17:30 20:45"},
            {"Ankara Gar", "Eskişehir Gar", "1:30", "280", "YHT-202", "07:15 10:00 13:30 18:00"},
            {"Ankara Gar", "Konya Gar", "1:50", "320", "YHT-303", "06:45 09:30 15:00 19:15"},
            {"İstanbul Söğütlüçeşme", "Eskişehir Gar", "2:40", "420", "YHT-202", "08:00 12:30 17:00"},
            {"İstanbul Söğütlüçeşme", "Konya Gar", "4:40", "690", "YHT-303", "07:30 16:30"},
            {"İstanbul Halkalı", "Bursa Gar", "2:15", "240", "YHT-101", "06:30 09:15 13:00 18:00"},
            {"Bursa Gar", "Ankara Gar", "4:00", "520", "YHT-202", "07:45 15:15"},
            {"Bursa Gar", "Eskişehir Gar", "1:50", "220", "YHT-202", "08:30 17:45"},
            {"İstanbul Halkalı", "İzmir Basmane", "6:30", "720", "EKS-401", "07:00 13:00 22:30"},
            {"Ankara Gar", "İzmir Basmane", "7:45", "780", "EKS-401", "08:15 19:30"},
            {"İzmir Basmane", "Denizli Gar", "3:00", "260", "EKS-107", "07:45 12:00 17:30"},
            {"İzmir Basmane", "Muğla Gar", "4:15", "340", "EKS-107", "09:00 15:45"},
            {"Denizli Gar", "Muğla Gar", "2:30", "210", "EKS-107", "10:30 16:15"},
            {"İzmir Basmane", "Antalya Gar", "7:00", "690", "EKS-502", "08:30 21:00"},
            {"Ankara Gar", "Antalya Gar", "6:45", "740", "EKS-502", "07:30 14:00 22:00"},
            {"Konya Gar", "Antalya Gar", "4:30", "450", "EKS-502", "10:00 18:30"},
            {"Denizli Gar", "Antalya Gar", "4:00", "380", "EKS-107", "11:15"},
            {"Muğla Gar", "Antalya Gar", "5:00", "420", "EKS-502", "12:00"},
            {"Ankara Gar", "Kayseri Gar", "3:40", "360", "EKS-603", "07:00 16:00"},
            {"Kayseri Gar", "Sivas Gar", "2:30", "230", "EKS-603", "11:00"},
            {"Konya Gar", "Adana Gar", "4:30", "420", "EKS-603", "08:45 17:15"},
            {"Ankara Gar", "Adana Gar", "6:00", "620", "EKS-603", "09:30 23:00"},
            {"Adana Gar", "Mersin Gar", "1:10", "120", "EKS-603", "06:30 09:00 12:00 15:00 18:30"},
            {"Adana Gar", "Gaziantep Gar", "3:50", "340", "EKS-906", "07:45 14:30"},
            {"Gaziantep Gar", "Diyarbakır Gar", "5:00", "410", "EKS-906", "08:00"},
            {"Ankara Gar", "Sivas Gar", "3:30", "420", "EKS-805", "08:00 13:15 18:45"},
            {"Sivas Gar", "Erzurum Gar", "7:00", "560", "EKS-805", "09:30"},
            {"Erzurum Gar", "Kars Gar", "3:20", "290", "EKS-805", "10:15 16:00"},
            {"Ankara Gar", "Kars Gar", "24:50", "980", "EKS-805", "18:00"},
            {"Ankara Gar", "Samsun Gar", "6:00", "540", "EKS-704", "08:30 22:15"},
            {"Sivas Gar", "Samsun Gar", "5:20", "430", "EKS-704", "07:30"},
            {"Samsun Gar", "Trabzon Gar", "4:00", "380", "EKS-704", "09:00 15:30"}
    };

    private final StationService stationService;
    private final TrainService trainService;
    private final TripService tripService;

    public DemoDataInitializer(StationService stationService, TrainService trainService, TripService tripService) {
        this.stationService = stationService;
        this.trainService = trainService;
        this.tripService = tripService;
    }

    @Override
    public void run(String... args) {
        if (!stationService.getAll().isEmpty()) {
            return;
        }
        log.info("Örnek veri oluşturuluyor, bu birkaç saniye sürebilir...");

        Map<String, Long> stationIds = new HashMap<>();
        for (String[] station : STATIONS) {
            StationResponse created = stationService.create(new StationRequest(station[0], station[1]));
            stationIds.put(station[0], created.id());
        }

        Map<String, Long> trainIds = new HashMap<>();
        for (String[] train : TRAINS) {
            TrainResponse created = trainService.create(
                    new TrainRequest(train[1], train[0], Integer.parseInt(train[2])));
            trainIds.put(train[0], created.id());
        }

        int tripCount = 0;
        for (int day = 0; day < DAYS; day++) {
            LocalDate date = LocalDate.now().plusDays(day);

            for (String[] route : ROUTES) {
                Long trainId = trainIds.get(route[4]);
                Long from = stationIds.get(route[0]);
                Long to = stationIds.get(route[1]);
                Duration duration = parseDuration(route[2]);
                BigDecimal basePrice = new BigDecimal(route[3]);

                for (String time : route[5].split(" ")) {
                    LocalDateTime departure = date.atTime(LocalTime.parse(time));
                    // Bugünün geçmiş saatlerine sefer eklenmez
                    if (departure.isBefore(LocalDateTime.now().plusHours(1))) {
                        continue;
                    }
                    BigDecimal price = priceFor(basePrice, departure);

                    // Gidiş ve dönüş
                    addTrip(trainId, from, to, departure, duration, price);
                    addTrip(trainId, to, from, departure, duration, price);
                    tripCount += 2;
                }
            }
        }
        log.info("Örnek veri hazır: {} istasyon, {} tren, {} sefer.", STATIONS.length, TRAINS.length, tripCount);
    }

    private void addTrip(Long trainId, Long from, Long to, LocalDateTime departure,
                         Duration duration, BigDecimal price) {
        tripService.create(new TripRequest(trainId, from, to, departure, departure.plus(duration), price));
    }

    // Yoğun saatlerde (07-09, 17-19) %15 pahalı, gece (22 sonrası, 06 öncesi) %20 ucuz
    private BigDecimal priceFor(BigDecimal basePrice, LocalDateTime departure) {
        int hour = departure.getHour();
        BigDecimal multiplier = BigDecimal.ONE;

        if ((hour >= 7 && hour < 9) || (hour >= 17 && hour < 19)) {
            multiplier = new BigDecimal("1.15");
        } else if (hour >= 22 || hour < 6) {
            multiplier = new BigDecimal("0.80");
        }
        return basePrice.multiply(multiplier).setScale(0, RoundingMode.HALF_UP);
    }

    // "4:20" -> 4 saat 20 dakika
    private Duration parseDuration(String value) {
        String[] parts = value.split(":");
        return Duration.ofHours(Long.parseLong(parts[0])).plusMinutes(Long.parseLong(parts[1]));
    }
}
