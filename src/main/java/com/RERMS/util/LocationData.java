package com.RERMS.util;

import java.util.List;
import java.util.Map;

public class LocationData {

    private static final Map<String, List<String>> DISTRICTS_BY_REGION = Map.<String, List<String>>ofEntries(
        Map.entry("Arusha", List.of("Arusha City", "Arusha Rural", "Karatu", "Longido", "Meru", "Monduli", "Ngorongoro")),
        Map.entry("Dar es Salaam", List.of("Ilala", "Kigamboni", "Kinondoni", "Temeke", "Ubungo")),
        Map.entry("Dodoma", List.of("Bahi", "Chamwino", "Chemba", "Dodoma City", "Kondoa", "Kongwa", "Mpwapwa")),
        Map.entry("Geita", List.of("Bukombe", "Chato", "Geita Town", "Geita", "Mbogwe", "Nyang'hwale")),
        Map.entry("Iringa", List.of("Iringa Rural", "Iringa Urban", "Kilolo", "Mafinga", "Mufindi")),
        Map.entry("Kagera", List.of("Biharamulo", "Bukoba Rural", "Bukoba Urban", "Karagwe", "Kyerwa", "Missenyi", "Muleba", "Ngara")),
        Map.entry("Katavi", List.of("Mlele", "Mpimbwe", "Nsimbo", "Tanganyika")),
        Map.entry("Kigoma", List.of("Buhigwe", "Kakonko", "Kasulu Rural", "Kasulu Urban", "Kibondo", "Kigoma Rural", "Kigoma Urban", "Uvinza")),
        Map.entry("Kilimanjaro", List.of("Hai", "Moshi Rural", "Moshi Urban", "Mwanga", "Rombo", "Same", "Siha")),
        Map.entry("Lindi", List.of("Kilwa", "Lindi Rural", "Lindi Urban", "Liwale", "Nachingwea", "Ruangwa")),
        Map.entry("Manyara", List.of("Babati Rural", "Babati Urban", "Hanang", "Kiteto", "Mbulu", "Mbulu Urban", "Simanjiro")),
        Map.entry("Mara", List.of("Bunda", "Butiama", "Musoma Rural", "Musoma Urban", "Rorya", "Serengeti", "Tarime")),
        Map.entry("Mbeya", List.of("Busokelo", "Chunya", "Kyela", "Mbarali", "Mbeya City", "Mbeya Rural", "Rungwe")),
        Map.entry("Morogoro", List.of("Gairo", "Kilombero", "Kilosa", "Morogoro Rural", "Morogoro Urban", "Mvomero", "Ulanga")),
        Map.entry("Mtwara", List.of("Masasi", "Mtwara Rural", "Mtwara Urban", "Nanyumbu", "Newala", "Tandahimba")),
        Map.entry("Mwanza", List.of("Ilemela", "Kwimba", "Magu", "Misungwi", "Mwanza City", "Nyamagana", "Sengerema", "Ukerewe")),
        Map.entry("Njombe", List.of("Ludewa", "Makambako", "Makete", "Njombe Rural", "Njombe Urban", "Wanging'ombe")),
        Map.entry("Pemba North", List.of("Micheweni", "Wete")),
        Map.entry("Pemba South", List.of("Chake Chake", "Mkoani")),
        Map.entry("Pwani", List.of("Bagamoyo", "Chalinze", "Kibaha", "Kibiti", "Kisarawe", "Mafia", "Mkuranga", "Rufiji")),
        Map.entry("Rukwa", List.of("Kalambo", "Nkasi", "Sumbawanga Rural", "Sumbawanga Urban")),
        Map.entry("Ruvuma", List.of("Mbinga", "Namtumbo", "Nyasa", "Songea Rural", "Songea Urban", "Tunduru")),
        Map.entry("Shinyanga", List.of("Kahama", "Kishapu", "Msalala", "Shinyanga Rural", "Shinyanga Urban", "Ushetu")),
        Map.entry("Simiyu", List.of("Bariadi", "Busega", "Itilima", "Maswa", "Meatu")),
        Map.entry("Singida", List.of("Ikungi", "Iramba", "Manyoni", "Mkalama", "Singida Rural", "Singida Urban")),
        Map.entry("Songwe", List.of("Ileje", "Mbozi", "Momba", "Songwe", "Tunduma")),
        Map.entry("Tabora", List.of("Igunga", "Kaliua", "Nzega", "Sikonge", "Tabora Urban", "Urambo", "Uyui")),
        Map.entry("Tanga", List.of("Handeni", "Kilindi", "Korogwe", "Lushoto", "Muheza", "Mkinga", "Pangani", "Tanga City")),
        Map.entry("Zanzibar North", List.of("Kaskazini A", "Kaskazini B")),
        Map.entry("Zanzibar South", List.of("Kati", "Kusini")),
        Map.entry("Zanzibar West", List.of("Magharibi A", "Magharibi B", "Mjini"))
    );

    public static List<String> getDistricts(String region) {
        return DISTRICTS_BY_REGION.getOrDefault(region, List.of());
    }

    public static List<String> getAllRegions() {
        return List.copyOf(DISTRICTS_BY_REGION.keySet());
    }

    public static List<String> getAllDistricts() {
        return DISTRICTS_BY_REGION.values().stream().flatMap(List::stream).distinct().sorted().toList();
    }
}
