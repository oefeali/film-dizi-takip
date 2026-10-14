package com.efeocakli.filmtakip.config;

import com.efeocakli.filmtakip.entity.Category;
import com.efeocakli.filmtakip.entity.Media;
import com.efeocakli.filmtakip.enums.MediaType;
import com.efeocakli.filmtakip.enums.Platform;
import com.efeocakli.filmtakip.enums.WatchStatus;
import com.efeocakli.filmtakip.repository.CategoryRepository;
import com.efeocakli.filmtakip.repository.MediaRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

import static com.efeocakli.filmtakip.enums.MediaType.*;
import static com.efeocakli.filmtakip.enums.Platform.*;
import static com.efeocakli.filmtakip.enums.WatchStatus.*;

/**
 * Uygulama her acildiginda H2 bellek-ici veritabanini 8 kategori + 50 film + 50 dizi
 * ile doldurur. Poster URL'leri internetten (Wikipedia/iTunes) onceden derlenmis
 * statik bir haritadan atanir; bulunamayanlar UI'da gradyan tasarima duser.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private final CategoryRepository categoryRepository;
    private final MediaRepository    mediaRepository;

    public DataSeeder(CategoryRepository categoryRepository, MediaRepository mediaRepository) {
        this.categoryRepository = categoryRepository;
        this.mediaRepository    = mediaRepository;
    }

    @Override
    public void run(String... args) {
        if (categoryRepository.count() > 0) return;

        // ===== 8 Kategori (renk + ikon ile) =====
        Category aksiyon    = cat("Aksiyon",     "Tempolu, dovus ve macera agirlikli yapimlar", "cat-aksiyon",    "bi-lightning-charge-fill");
        Category bilimKurgu = cat("Bilim Kurgu", "Gelecek, teknoloji ve bilim temali yapimlar", "cat-bilimkurgu", "bi-stars");
        Category drama      = cat("Drama",       "Duygusal ve karakter odakli yapimlar",        "cat-drama",      "bi-mask");
        Category komedi     = cat("Komedi",      "Eglenceli ve mizahi yapimlar",                "cat-komedi",     "bi-emoji-laughing");
        Category korku      = cat("Korku",       "Gerilim ve korku temali yapimlar",            "cat-korku",      "bi-eye-fill");
        Category suc        = cat("Suc",         "Mafya, soygun ve organize suc yapimlari",     "cat-suc",        "bi-fingerprint");
        Category gerilim    = cat("Gerilim",     "Psikolojik gerilim ve zihin bukucu yapimlar", "cat-gerilim",    "bi-exclamation-triangle-fill");
        Category fantastik  = cat("Fantastik",   "Buyu, ejderha ve fantastik evren yapimlari",  "cat-fantastik",  "bi-magic");

        // ===== 50 FILM =====
        f("John Wick", NETFLIX, IZLENDI, 8, aksiyon, "Emekli tetikci, ona hediye edilen kopegi oldurenleri bulmak icin yeniden silah basina geciyor.");
        f("Mad Max: Fury Road", AMAZON_PRIME, IZLENDI, 8, aksiyon, "Post-apokaliptik bir cehennemde gerceklesen amansiz bir kovalamaca ve ozgurluk destani.");
        f("The Dark Knight", BLUTV, IZLENDI, 10, aksiyon, "Batman ile kurallari altust eden Joker arasinda Gotham'in kaderi icin verilen olum-kalim savasi.");
        f("Gladiator", AMAZON_PRIME, IZLENECEK, 9, aksiyon, "Imparatorun ihaneti ile ailesini kaybeden Maximus'un Roma arenasinda adalet arayisi.");
        f("Mission: Impossible – Rogue Nation", NETFLIX, IZLENIYOR, 8, aksiyon, "Ethan Hunt, IMF'yi yikmak icin kurulmus gizli orgut Syndicate'e karsi tek basina savasiyor.");
        f("Die Hard", DIGER, IZLENDI, 8, aksiyon, "Yilbasi gecesi bir gokdelende rehin alinan esini kurtarmak icin tek basina mucadele veren polis.");
        f("Top Gun: Maverick", DISNEY_PLUS, IZLENIYOR, 9, aksiyon, "Efsanevi pilot Maverick, imkansiz bir gorev icin yeni nesil pilotlari hayatta kalmaya hazirliyor.");
        f("Avengers: Endgame", DISNEY_PLUS, IZLENDI, 8, aksiyon, "Thanos'un yikiminin ardindan kahramanlar evreni kurtarmak icin son bir sans ariyorlar.");
        f("The Bourne Identity", AMAZON_PRIME, IZLENECEK, 7, aksiyon, "Denizden cikarilan kimliksiz bir adam, gecmisini ve gercek kimligini arastirirken tehlikelerle yuzlesiyor.");
        f("Kill Bill: Vol. 1", NETFLIX, IZLENDI, 8, aksiyon, "Dugununde suikaste ugrayan Gelin, intikam icin eski suikast orgutundeki herkesi tek tek avlamaya basliyor.");
        f("Taken", BLUTV, IZLENDI, 7, aksiyon, "Kizi Paris'te kacirilan eski CIA ajaninin 96 saatte verdigi amansiz kurtarma mucadelesi.");

        f("Matrix", NETFLIX, IZLENDI, 9, bilimKurgu, "Bir programci, yasadigi duzeni sorgular ve gercekligin simule edilmis bir dunyadan ibaret oldugunu ogrenir.");
        f("Dune", BLUTV, IZLENECEK, null, bilimKurgu, "Arrakis gezegeninin kontrolu icin devasa hanedanlik savasi ve genc Paul Atreides'in yolculugu.");
        f("Interstellar", DISNEY_PLUS, IZLENDI, 10, bilimKurgu, "Bir grup astronot, insanligi kurtarmak icin uzay-zaman gecitlerini asarak baska gezegenler ariyor.");
        f("Blade Runner 2049", AMAZON_PRIME, IZLENECEK, null, bilimKurgu, "Bir replikant dedektifin eski Blade Runner Rick Deckard'i bulurken karsilastigi varolussal gizem.");
        f("Arrival", NETFLIX, IZLENDI, 9, bilimKurgu, "Uzayli gemileri dunyaya inince dilbilimci Louise Banks uzaylilarin dilini ve gercek amacini cozmeye calisiyor.");
        f("The Martian", DISNEY_PLUS, IZLENIYOR, 8, bilimKurgu, "NASA astronotu Mark Watney, Mars'ta yalniz kalinca bilimsel zekasiyla hayatta kalmaya calisiyor.");
        f("Ex Machina", AMAZON_PRIME, IZLENDI, 8, bilimKurgu, "Bir programci, patronunun yapay zeka android Ava ile Turing testi uygulamasi icin izole bir tatile gonderiliyor.");
        f("Gravity", NETFLIX, IZLENDI, 7, bilimKurgu, "Uzay mekiginde meydana gelen felaket sonrasi astronot Ryan Stone hayatta kalma mucadelesi veriyor.");
        f("Ready Player One", BLUTV, IZLENECEK, null, bilimKurgu, "2045 yilinda herkesin kactigi sanal gerceklik dunyasinda gizli bir hazine avina cikiliyor.");
        f("Annihilation", AMAZON_PRIME, IZLENIYOR, 7, bilimKurgu, "Gizemli bir bariyer ardindaki bolgeye giren biyolog grubu dogayi degistiren sirlarla yuzlesiyor.");
        f("District 9", DIGER, IZLENDI, 8, bilimKurgu, "Dunya'ya siginmak zorunda kalan uzaylilarin gettolastirilmasi uzerine kurulu distopik film.");
        f("Moon", DIGER, IZLENECEK, null, bilimKurgu, "Ay'daki enerji tesisinde tek basina calisan Sam Bell, gorev sonunda sarsici bir gercekle yuzlesiyor.");

        f("The Shawshank Redemption", DIGER, IZLENDI, 10, drama, "Haksiz yere mahkum edilen Andy Dufresne, Shawshank cezaevinde umudun ve dostlugun mucadelesini veriyor.");
        f("Forrest Gump", AMAZON_PRIME, IZLENDI, 9, drama, "Saf kalpli Forrest Gump'in tarihin pek cok onemli anina taniklik eden efsanevi yasam hikayesi.");
        f("The Pursuit of Happyness", NETFLIX, IZLENDI, 8, drama, "Evsiz kalan bir adam, oglu icin her turlu zorlugun altinda hayallerini gerceklestirmeye calisiyor.");
        f("Schindler's List", DIGER, IZLENECEK, null, drama, "Bir Alman fabrikatorunun savas sirasinda binlerce Yahudi'nin hayatini kurtardigi gercek hikaye.");
        f("A Beautiful Mind", AMAZON_PRIME, IZLENDI, 8, drama, "Dahi matematikci John Nash'in Nobel'e uzanan yolculugu ve schizofreniye karsi verdigi mucadele.");
        f("12 Angry Men", DIGER, IZLENDI, 9, drama, "Bir cinayet davasinin tek bir juri odasinda 12 kisi tarafindan tartisildigi insan dogasini sorgulayan klasik.");
        f("Braveheart", BLUTV, IZLENECEK, null, drama, "13. yuzyil Iskocyasi'nda Ingiliz tiranlarina karsi William Wallace'in destansi ozgurluk savasi.");
        f("V for Vendetta", NETFLIX, IZLENDI, 8, drama, "Maskeli devrimci V'nin totaliter bir hukumete karsi verdigi bireysel ozgurluk savasinin hikayesi.");
        f("The Green Mile", AMAZON_PRIME, IZLENDI, 8, drama, "Olum koridorunda olaganustu bir yetenege sahip John Coffey ile gardiyan arasinda gelisen dokunakli hikaye.");
        f("American History X", DIGER, IZLENECEK, null, drama, "Beyaz ustunculuk ideolojisini benimseyen bir gencin gerceklerle yuzlestigi sarsici donusum hikayesi.");

        f("The Hangover", BLUTV, IZLENDI, 7, komedi, "Las Vegas'ta bekarliga veda partisi yapan bir grubun sabah hicbir seyi hatirlamadigi komedi klasigi.");
        f("The Grand Budapest Hotel", DISNEY_PLUS, IZLENDI, 8, komedi, "Bir otelin efsanevi concierge'i Gustave H. ile genc lobi gorevlisinin rengarenk macerasi.");
        f("Superbad", DIGER, IZLENDI, 7, komedi, "Lise mezuniyetinden once son bir partide guzel hatiralar birakmak isteyen iki arkadasin komik macerasi.");
        f("Home Alone", DIGER, IZLENDI, 8, komedi, "Yilbasinda yanlislikla evde birakilan 8 yasindaki Kevin'in iki hirsiza akilli tuzaklar kurdugu komedi.");
        f("Deadpool", DISNEY_PLUS, IZLENIYOR, 8, komedi, "Mutasyon geciren Wade Wilson'in konuskan, kaotik anti-kahraman olarak intikam aldigi eglenceli film.");
        f("The Big Lebowski", DIGER, IZLENECEK, null, komedi, "Kendisini Dude olarak tanitan tembel adamin yanlis kimlik yuzunden komik olaylara suruklenisi.");
        f("Ted", AMAZON_PRIME, IZLENDI, 7, komedi, "Canlanan oyuncak ayisi Ted ile ev arkadasi John'un olgunlasma yolundaki komik maceralari.");
        f("Elf", DIGER, IZLENDI, 7, komedi, "Kuzey Kutbu'nda buyuyen bir insanin New York'ta gercek ailesini arama hikayesi.");

        f("Hereditary", EXXEN, IZLENECEK, null, korku, "Anne olumunden sonra bir ailenin karsilastigi kalitsal sirlar onlari karanliga suruklerken.");
        f("The Conjuring", NETFLIX, IZLENECEK, null, korku, "Paranormal arastirmacilarin issaz bir ciftlikte korkunc varliklarla mucadelesini anlatan gercek hikaye.");
        f("The Shining", AMAZON_PRIME, IZLENECEK, null, korku, "Kis boyunca kapanan bir otelde bekcilik yapan yazar Jack Torrance gizemli gucler tarafindan cildiriyor.");
        f("IT", BLUTV, IZLENECEK, null, korku, "Derry kasabasindaki cocuklari korkutan gizemli palyaco Pennywise'e karsi bir grup gencin cesareti.");

        f("Goodfellas", AMAZON_PRIME, IZLENDI, 9, suc, "New York'un en buyuk mafia ailelerinden birine dahil olan Henry Hill'in yukselisi ve ihanetle cokusu.");

        f("Inception", NETFLIX, IZLENDI, 9, gerilim, "Ruyalara girerek sirlar calan Dom Cobb'un bir hastanin zihnine fikir ekme gorevindeki zihin bukucu macera.");
        f("Fight Club", NETFLIX, IZLENDI, 9, gerilim, "Kimliksiz bir adamin karizmatik Tyler Durden ile kurdugu yikici savas kulubu ve sarsici gercek.");
        f("Get Out", NETFLIX, IZLENDI, 8, gerilim, "Beyaz kiz arkadasinin ailesini ziyarete giden siyahi gencin tuhaf bir deneyin hedefi oldugunu ogrenmesi.");
        f("A Quiet Place", AMAZON_PRIME, IZLENIYOR, 8, gerilim, "Ses duydugunda saldiran yaratiklarin bastirdigi dunyada kucuk bir ailenin sessiz hayatta kalma savasi.");

        // ===== 50 DIZI =====
        s("24", DIGER, IZLENDI, 8, aksiyon, "CTU ajani Jack Bauer'in her bolumun gercek zamanla esleştigi 24 saat icinde verdigi aksiyonlu mucadele.");
        s("Jack Ryan", AMAZON_PRIME, IZLENIYOR, 8, aksiyon, "CIA analisti Jack Ryan'in gercek bir sahaya adim atarak kuresel tehditlerle mucadelesini anlatan gerilim.");
        s("Sherlock", NETFLIX, IZLENDI, 9, aksiyon, "Gunumuz Londra'sinda dahice zekasiyla bilinen dedektif Sherlock Holmes ve Dr. Watson'in suc cozme maceralari.");
        s("The Boys", AMAZON_PRIME, IZLENIYOR, 9, aksiyon, "Yolsuzluga batmis superkahraman sirketine karsi isyan eden keskin dilli bir grubun hicivli hikayesi.");
        s("Arrow", DIGER, IZLENECEK, null, aksiyon, "Oliver Queen'in kayiptan donduğu Star City'de hakkaniyeti saglamak icin ok atan bir vigilante olmasi.");

        s("Dark", NETFLIX, IZLENIYOR, 9, bilimKurgu, "Almanya'nin Winden kasabasinda dort aile, zamani asan esrarengiz olaylar ve kader donguleriyle icice geciyor.");
        s("Stranger Things", NETFLIX, IZLENIYOR, 8, bilimKurgu, "1980'lerin Hawkins kasabasinda bir cocugun kaybolmasi ve arkadaslarinin supernaturel olaylarla yuzlesmesi.");
        s("Black Mirror", NETFLIX, IZLENDI, 9, bilimKurgu, "Teknolojinin ve toplumun karanlik yuzunu keskin bir dille sorgulayan, her bolumu bagimsiz antoloji dizisi.");
        s("Westworld", DIGER, IZLENECEK, null, bilimKurgu, "Robot kovboylarin yasadigi yapay gerceklik tema parkinda giderek bilinclenen androidlerin hikayesi.");
        s("The Expanse", AMAZON_PRIME, IZLENECEK, null, bilimKurgu, "Insanligin Gunes Sistemi'ne yayilmasinin ardindan Mars, Dunya ve kusak halklari arasindaki siyasi gerilim.");
        s("Altered Carbon", NETFLIX, IZLENDI, 7, bilimKurgu, "Bilincin dijital saklanabildiği bir dunyada tekrar diriltilen suikasci Takeshi Kovacs'in cinayet sorusturmasi.");
        s("Lost", DIGER, IZLENDI, 8, bilimKurgu, "Issaz bir adaya dusen yolcular hayatta kalmaya ve adanin esrarengiz sirlarini cozmeye calisiyor.");
        s("Severance", AMAZON_PRIME, IZLENIYOR, 9, bilimKurgu, "Calisanlarin is ve ozel hayat belleklerinin tamamen ayrildigi bir sirketin gizli sirlarini anlatan dizi.");
        s("Fringe", DIGER, IZLENECEK, null, bilimKurgu, "FBI'in gizli Fringe Birimi olaganustu olaylar ve paralel evrenlerle gidererek derinlesen bir gizemi arastiriyor.");
        s("For All Mankind", DIGER, IZLENECEK, null, bilimKurgu, "Sovyetler'in Ay'a ilk inen ulke oldugu alternatif tarihte NASA'nin uzay yarisi mucadelesini anlatir.");

        s("House of Cards", NETFLIX, IZLENECEK, null, drama, "Guc hirsiyla yanip tutusan politikaci Frank Underwood'un Washington'in zirvesine tirmanisinin kirli oyunlari.");
        s("Succession", DIGER, IZLENIYOR, 9, drama, "Medya imparatorlugu sahibinin cocuklarinin liderlik koltugu icin birbirlerine dusman oldugu guc savasi.");
        s("Ozark", NETFLIX, IZLENDI, 8, drama, "Kara para aklayan bir mali danismanin ailesini korumak icin kartellerin kurallarini oynamak zorunda kaldigi dizi.");
        s("Chernobyl", DIGER, IZLENDI, 10, drama, "1986 Cernobil nukleer felaketinin nasil yasandigini ve sonrasindaki ortbas girisimlerini anlatan mini dizi.");
        s("The Last of Us", DIGER, IZLENIYOR, 10, drama, "Mantar salgininin yayildigi post-apokaliptik dunyada Joel ve Ellie'nin zorlu hayatta kalma yolculugu.");
        s("The Crown", NETFLIX, IZLENECEK, null, drama, "Ingiliz Kraliyet Ailesi'nin ic entrikalarini ve dunya sahnesiyle gerilimini kralicanin gozunden anlatan dizi.");
        s("Squid Game", NETFLIX, IZLENDI, 8, drama, "Ekonomik cokus esiğindeki insanlarin buyuk para odulu icin olum oyunlarinda yarismasini anlatan Koreli dizi.");
        s("Yellowstone", DIGER, IZLENECEK, null, drama, "Montana'da ayakta kalmaya calisan Dutton ailesi rancinin toprak ve guc golgesindeki surekli gerilimi.");

        s("The Office", DISNEY_PLUS, IZLENDI, 9, komedi, "Bir kagit sirketinin Scranton ofisinin gunluk sacmaliklarina sahte belgesel formatiyla odaklanan komedi klasigi.");
        s("Brooklyn Nine-Nine", DIGER, IZLENDI, 8, komedi, "New York Brooklyn Kriminal Sorusturma Bolumu'ndeki dedektiflerin ve renkli karakterlerin saglikli komedisi.");
        s("Friends", DIGER, IZLENDI, 9, komedi, "Alti arkadasin New York'ta yillarca suren arkadas grubu yasami ve birbirinden komik gunluk maceralari.");
        s("How I Met Your Mother", DIGER, IZLENECEK, null, komedi, "Babanin cocuklarina anneleriyle nasil tanistigini anlattigi yillara yayilan komik geriye donuk hikayeler.");
        s("The Big Bang Theory", DIGER, IZLENDI, 8, komedi, "Asiri zeki ama sosyal becerileri eksik fizik bilim insanlarinin komsu Penny ile yasadigi mizahi iliskiler.");
        s("Parks and Recreation", DIGER, IZLENECEK, null, komedi, "Indiana'nin kucuk kasabasindaki belediye parklari calisanlarinin sacma ve neseli gunluk maceralari.");
        s("Fleabag", AMAZON_PRIME, IZLENDI, 9, komedi, "Londra'da yalniz yasayan ozgur ruhlu Fleabag'in ailesi ve ask hayati etrafindaki berrak ic dunyasini gosteren komedi.");
        s("Ted Lasso", DIGER, IZLENIYOR, 9, komedi, "Futbol konusunda tecrubesiz Amerikan kocu Ted Lasso'nun bir Ingiliz takimini durust kalple yonetmesi.");
        s("Arrested Development", NETFLIX, IZLENECEK, null, komedi, "Servetini kaybeden zengin Bluth ailesinin hayatta kalmaya calistigi kaotik ve komik surec.");

        s("The Haunting of Hill House", NETFLIX, IZLENECEK, null, korku, "Hill House'da kalan Crain ailesi yillar sonra korkunc anilari ve hayaletlerle yeniden yuzlesiyor.");
        s("The Terror", AMAZON_PRIME, IZLENECEK, null, korku, "19. yuzyilda Arktika'da buz altinda mahsur kalan iki Ingiliz kesif gemisinin zorlu hayatta kalma mucadelesi.");
        s("Bates Motel", DIGER, IZLENDI, 8, korku, "Psycho karakteri Norman Bates'in gencligini ve annesiyle iliskisinin psikolojik cozulusunu anlatan on hikaye.");
        s("Penny Dreadful", DIGER, IZLENECEK, null, korku, "Victorian Londra'sinda Frankenstein, Dracula ve Dorian Gray gibi efsanevi karakterlerin birlestigi gotik destan.");
        s("Castle Rock", DIGER, IZLENECEK, null, korku, "Stephen King evreninden ilham alan, Kuzey Maine kasabasi Castle Rock'ta gecen gerilimli antoloji dizisi.");
        s("American Horror Story", DIGER, IZLENIYOR, 7, korku, "Her sezon farkli bir korku temasi ve karakter kumeliyle gelen, sasirtan antoloji gerilim dizisi.");

        s("Breaking Bad", NETFLIX, IZLENDI, 10, suc, "Terminal hastaligi teshisi konulan kimya ogretmeni Walter White'in aile guvenligi icin suc dunyasina adim atisi.");
        s("Peaky Blinders", NETFLIX, IZLENIYOR, 9, suc, "Savas sonrasi Birmingham'da Shelby ailesi liderligindeki suc orgutunun guc ve hukumetle amansiz kapismasi.");
        s("The Wire", DIGER, IZLENDI, 9, suc, "Baltimore'da suc ve yolsuzlugu polisin ve uyusturucu saflarinin gozunden anlatan gercekci dizi.");
        s("The Sopranos", DIGER, IZLENDI, 9, suc, "Hem aile hem mafia dunyasinin yukunu tasiyan New Jersey mobster Tony Soprano'nun ic ve dis catismalari.");
        s("Narcos", NETFLIX, IZLENDI, 9, suc, "Pablo Escobar liderliginde Kolombiya uyusturucu imparatorlugunun yukselisini anlatan gercek olaylara dayali dizi.");
        s("Money Heist (La Casa de Papel)", NETFLIX, IZLENDI, 9, suc, "Profesor liderligindeki grubun Ispanya Darphanesi'ne duzenledigi buyuk soygunun nefes kesen hikayesi.");
        s("Prison Break", NETFLIX, IZLENDI, 9, suc, "Abisini olum cezasindan kurtarmak icin kasitli tutuklanip hapishanede kacis plani kuran kardesin hikayesi.");
        s("Better Call Saul", NETFLIX, IZLENDI, 9, suc, "Saul Goodman'in bir avukattan yolsuzluga gomulu bir dunyaya adim adim suruklenis hikayesi.");

        s("Mindhunter", NETFLIX, IZLENDI, 9, gerilim, "1970'lerin sonunda FBI ajanlarinin seri katillerin zihinlerini cozme ve profilleme tekniklerini gelistirmesi.");

        s("The Witcher", NETFLIX, IZLENECEK, null, fantastik, "Canavar avcisi Geralt of Rivia'nin kaderle baglanan uc paralel hikayesinin destansi fantastik anlatimi.");
        s("The Mandalorian", DISNEY_PLUS, IZLENIYOR, 8, fantastik, "Galaksi'de kendi etigiyle yasayan bir Mandalorlu odul avcisinin gizemli bir cocugu koruma yolculugu.");
        s("Game of Thrones", DIGER, IZLENDI, 9, fantastik, "Yedi Kralligi yonetmek icin savasian hanedanlarin ve kuzeyden gelen buyuk tehdidin destansi hikayesi.");
    }

    // ── Yardimci metotlar ───────────────────────────────────────────────

    private Category cat(String name, String desc, String colorClass, String icon) {
        return categoryRepository.save(new Category(name, desc, colorClass, icon));
    }

    private void f(String title, Platform platform, WatchStatus status, Integer rating,
                   Category category, String description) {
        save(FILM, title, platform, status, rating, category, description);
    }

    private void s(String title, Platform platform, WatchStatus status, Integer rating,
                   Category category, String description) {
        save(DIZI, title, platform, status, rating, category, description);
    }

    private void save(MediaType type, String title, Platform platform, WatchStatus status,
                       Integer rating, Category category, String description) {
        Media m = new Media(title, type, platform, status, rating, category);
        m.setDescription(description);
        m.setPosterUrl(POSTERS.get(title));   // bulunamazsa null -> UI gradyana duser
        mediaRepository.save(m);
    }

    // ── Internetten onceden derlenmis poster URL haritasi ───────────────
    private static final Map<String, String> POSTERS = new HashMap<>();
    static {
        POSTERS.put("12 Angry Men", "https://upload.wikimedia.org/wikipedia/commons/thumb/b/b5/12_Angry_Men_%281957_film_poster%29.jpg/330px-12_Angry_Men_%281957_film_poster%29.jpg");
        POSTERS.put("24", "https://upload.wikimedia.org/wikipedia/commons/thumb/3/33/24-Logo.svg/330px-24-Logo.svg.png");
        POSTERS.put("A Beautiful Mind", "https://upload.wikimedia.org/wikipedia/en/b/b8/A_Beautiful_Mind_Poster.jpg");
        POSTERS.put("A Quiet Place", "https://upload.wikimedia.org/wikipedia/en/a/a0/A_Quiet_Place_film_poster.png");
        POSTERS.put("Altered Carbon", "https://upload.wikimedia.org/wikipedia/en/thumb/a/a0/Altered_Carbon_title.jpg/330px-Altered_Carbon_title.jpg");
        POSTERS.put("American History X", "https://upload.wikimedia.org/wikipedia/en/3/39/American_History_X_poster.png");
        POSTERS.put("American Horror Story", "https://upload.wikimedia.org/wikipedia/commons/thumb/3/39/American_Horror_Story_%28FX_television_series%29_red_logo.svg/330px-American_Horror_Story_%28FX_television_series%29_red_logo.svg.png");
        POSTERS.put("Annihilation", "https://upload.wikimedia.org/wikipedia/en/f/f6/Annihilation_%28film%29.png");
        POSTERS.put("Arrested Development", "https://upload.wikimedia.org/wikipedia/commons/thumb/e/e3/Arrested_Development.svg/330px-Arrested_Development.svg.png");
        POSTERS.put("Arrival", "https://upload.wikimedia.org/wikipedia/en/d/df/Arrival%2C_Movie_Poster.jpg");
        POSTERS.put("Arrow", "https://upload.wikimedia.org/wikipedia/en/1/1b/Arrow_Intertitle.png");
        POSTERS.put("Avengers: Endgame", "https://upload.wikimedia.org/wikipedia/en/0/0d/Avengers_Endgame_poster.jpg");
        POSTERS.put("Bates Motel", "https://upload.wikimedia.org/wikipedia/en/thumb/2/23/BatesMotelTitle.jpg/330px-BatesMotelTitle.jpg");
        POSTERS.put("Better Call Saul", "https://upload.wikimedia.org/wikipedia/en/thumb/8/8a/Better_Call_Saul_logo.svg/330px-Better_Call_Saul_logo.svg.png");
        POSTERS.put("Black Mirror", "https://is1-ssl.mzstatic.com/image/thumb/Video123/v4/9d/d1/f8/9dd1f8ec-71eb-4088-40a0-36aec48ba6db/pr_source.png/600x600bb.jpg");
        POSTERS.put("Blade Runner 2049", "https://upload.wikimedia.org/wikipedia/en/9/9b/Blade_Runner_2049_poster.png");
        POSTERS.put("Braveheart", "https://upload.wikimedia.org/wikipedia/en/e/e1/Braveheart_film_poster.png");
        POSTERS.put("Breaking Bad", "https://upload.wikimedia.org/wikipedia/commons/thumb/7/77/Breaking_Bad_logo.svg/330px-Breaking_Bad_logo.svg.png");
        POSTERS.put("Brooklyn Nine-Nine", "https://upload.wikimedia.org/wikipedia/commons/thumb/8/8a/Brooklyn_Nine-Nine_Logo.png/330px-Brooklyn_Nine-Nine_Logo.png");
        POSTERS.put("Castle Rock", "https://upload.wikimedia.org/wikipedia/en/thumb/8/8a/CastleRock.png/330px-CastleRock.png");
        POSTERS.put("Chernobyl", "https://upload.wikimedia.org/wikipedia/en/a/a7/Chernobyl_2019_Miniseries.jpg");
        POSTERS.put("Dark", "https://is1-ssl.mzstatic.com/image/thumb/Video221/v4/04/a4/82/04a482ab-7fff-ee8a-cf4a-b13302b19478/AMC_DW_S4_iTunes_CoverArt_3000x3000.png/600x600bb.jpg");
        POSTERS.put("Deadpool", "https://upload.wikimedia.org/wikipedia/en/2/23/Deadpool_%282016_poster%29.png");
        POSTERS.put("Die Hard", "https://upload.wikimedia.org/wikipedia/en/c/ca/Die_Hard_%281988_film%29_poster.jpg");
        POSTERS.put("District 9", "https://upload.wikimedia.org/wikipedia/en/d/d7/District_nine_ver2.jpg");
        POSTERS.put("Dune", "https://upload.wikimedia.org/wikipedia/en/8/8e/Dune_%282021_film%29.jpg");
        POSTERS.put("Elf", "https://upload.wikimedia.org/wikipedia/en/d/df/Elf_movie.jpg");
        POSTERS.put("Ex Machina", "https://upload.wikimedia.org/wikipedia/en/thumb/b/ba/Ex-machina-uk-poster.jpg/330px-Ex-machina-uk-poster.jpg");
        POSTERS.put("Fight Club", "https://upload.wikimedia.org/wikipedia/en/f/fc/Fight_Club_poster.jpg");
        POSTERS.put("Fleabag", "https://upload.wikimedia.org/wikipedia/commons/thumb/0/08/Fleabag_titlecard.png/330px-Fleabag_titlecard.png");
        POSTERS.put("For All Mankind", "https://upload.wikimedia.org/wikipedia/en/f/f3/For_All_Mankind_Title_Card.png");
        POSTERS.put("Forrest Gump", "https://upload.wikimedia.org/wikipedia/en/6/67/Forrest_Gump_poster.jpg");
        POSTERS.put("Game of Thrones", "https://upload.wikimedia.org/wikipedia/en/thumb/d/d8/Game_of_Thrones_title_card.jpg/330px-Game_of_Thrones_title_card.jpg");
        POSTERS.put("Get Out", "https://upload.wikimedia.org/wikipedia/en/a/a3/Get_Out_poster.png");
        POSTERS.put("Gladiator", "https://upload.wikimedia.org/wikipedia/en/f/fb/Gladiator_%282000_film_poster%29.png");
        POSTERS.put("Goodfellas", "https://upload.wikimedia.org/wikipedia/en/7/7b/Goodfellas.jpg");
        POSTERS.put("Gravity", "https://upload.wikimedia.org/wikipedia/en/f/f6/Gravity_Poster.jpg");
        POSTERS.put("Hereditary", "https://upload.wikimedia.org/wikipedia/en/d/d9/Hereditary.png");
        POSTERS.put("Home Alone", "https://upload.wikimedia.org/wikipedia/en/7/76/Home_alone_poster.jpg");
        POSTERS.put("House of Cards", "https://upload.wikimedia.org/wikipedia/en/thumb/3/3f/House_of_Cards_title_card.png/330px-House_of_Cards_title_card.png");
        POSTERS.put("How I Met Your Mother", "https://upload.wikimedia.org/wikipedia/commons/thumb/f/fd/HowIMetYourMother.svg/330px-HowIMetYourMother.svg.png");
        POSTERS.put("IT", "https://upload.wikimedia.org/wikipedia/en/5/5a/It_%282017%29_poster.jpg");
        POSTERS.put("Inception", "https://upload.wikimedia.org/wikipedia/en/2/2e/Inception_%282010%29_theatrical_poster.jpg");
        POSTERS.put("Interstellar", "https://upload.wikimedia.org/wikipedia/en/b/bc/Interstellar_film_poster.jpg");
        POSTERS.put("Jack Ryan", "https://upload.wikimedia.org/wikipedia/en/1/12/Jack_Ryan.png");
        POSTERS.put("John Wick", "https://upload.wikimedia.org/wikipedia/en/9/98/John_Wick_TeaserPoster.jpg");
        POSTERS.put("Kill Bill: Vol. 1", "https://upload.wikimedia.org/wikipedia/en/2/2c/Kill_Bill_Volume_1.png");
        POSTERS.put("Lost", "https://upload.wikimedia.org/wikipedia/commons/thumb/f/f3/Lost_main_title.svg/330px-Lost_main_title.svg.png");
        POSTERS.put("Mad Max: Fury Road", "https://upload.wikimedia.org/wikipedia/en/6/6e/Mad_Max_Fury_Road.jpg");
        POSTERS.put("Matrix", "https://upload.wikimedia.org/wikipedia/en/d/db/The_Matrix.png");
        POSTERS.put("Mindhunter", "https://is1-ssl.mzstatic.com/image/thumb/Video126/v4/68/c5/d7/68c5d755-c28d-a161-6284-25fcb314e523/pr_source.lsr/600x600bb.jpg");
        POSTERS.put("Mission: Impossible – Rogue Nation", "https://upload.wikimedia.org/wikipedia/en/f/fb/Mission_Impossible_Rogue_Nation_poster.jpg");
        POSTERS.put("Moon", "https://upload.wikimedia.org/wikipedia/en/a/af/Moon_%282009_film%29.jpg");
        POSTERS.put("Narcos", "https://upload.wikimedia.org/wikipedia/en/thumb/0/0a/Narcos_title_card.jpg/330px-Narcos_title_card.jpg");
        POSTERS.put("Ozark", "https://is1-ssl.mzstatic.com/image/thumb/Video221/v4/c4/56/4b/c4564b6c-f270-05e2-eac4-d8ab7accd469/Ozark_Law_S2_3000x3000.jpg/600x600bb.jpg");
        POSTERS.put("Peaky Blinders", "https://upload.wikimedia.org/wikipedia/en/thumb/e/e8/Peaky_Blinders_titlecard.jpg/330px-Peaky_Blinders_titlecard.jpg");
        POSTERS.put("Penny Dreadful", "https://upload.wikimedia.org/wikipedia/en/thumb/a/a9/Penny_Dreadful_title_card.jpg/330px-Penny_Dreadful_title_card.jpg");
        POSTERS.put("Prison Break", "https://upload.wikimedia.org/wikipedia/en/d/d3/Prison-break-s1-intro.jpg");
        POSTERS.put("Ready Player One", "https://upload.wikimedia.org/wikipedia/en/7/74/Ready_Player_One_%28film%29.png");
        POSTERS.put("Schindler's List", "https://upload.wikimedia.org/wikipedia/en/3/38/Schindler%27s_List_movie.jpg");
        POSTERS.put("Sherlock", "https://upload.wikimedia.org/wikipedia/en/thumb/4/4d/Sherlock_titlecard.jpg/330px-Sherlock_titlecard.jpg");
        POSTERS.put("Squid Game", "https://upload.wikimedia.org/wikipedia/commons/thumb/5/57/Squid_Game_2021_vector_logo_english.svg/330px-Squid_Game_2021_vector_logo_english.svg.png");
        POSTERS.put("Stranger Things", "https://upload.wikimedia.org/wikipedia/commons/thumb/3/38/Stranger_Things_logo.png/330px-Stranger_Things_logo.png");
        POSTERS.put("Superbad", "https://upload.wikimedia.org/wikipedia/en/8/8b/Superbad_Poster.png");
        POSTERS.put("Taken", "https://upload.wikimedia.org/wikipedia/en/e/ed/Taken_film_poster.jpg");
        POSTERS.put("Ted", "https://upload.wikimedia.org/wikipedia/en/d/d4/Ted_%28film%29.png");
        POSTERS.put("Ted Lasso", "https://upload.wikimedia.org/wikipedia/en/thumb/7/73/Tedlassotitlecard.jpg/330px-Tedlassotitlecard.jpg");
        POSTERS.put("The Big Bang Theory", "https://upload.wikimedia.org/wikipedia/commons/thumb/1/13/TBBT_logo.svg/330px-TBBT_logo.svg.png");
        POSTERS.put("The Big Lebowski", "https://upload.wikimedia.org/wikipedia/en/3/35/Biglebowskiposter.jpg");
        POSTERS.put("The Bourne Identity", "https://upload.wikimedia.org/wikipedia/en/a/ae/BourneIdentityfilm.jpg");
        POSTERS.put("The Boys", "https://upload.wikimedia.org/wikipedia/commons/thumb/6/68/The_Boys_TV_series_logo.svg/330px-The_Boys_TV_series_logo.svg.png");
        POSTERS.put("The Conjuring", "https://upload.wikimedia.org/wikipedia/en/8/8c/The_Conjuring_poster.jpg");
        POSTERS.put("The Crown", "https://upload.wikimedia.org/wikipedia/en/thumb/1/18/The_Crown_Title_Card.jpg/330px-The_Crown_Title_Card.jpg");
        POSTERS.put("The Dark Knight", "https://upload.wikimedia.org/wikipedia/en/1/1c/The_Dark_Knight_%282008_film%29.jpg");
        POSTERS.put("The Grand Budapest Hotel", "https://upload.wikimedia.org/wikipedia/en/1/1c/The_Grand_Budapest_Hotel.png");
        POSTERS.put("The Green Mile", "https://upload.wikimedia.org/wikipedia/en/e/e2/The_Green_Mile_%28movie_poster%29.jpg");
        POSTERS.put("The Hangover", "https://upload.wikimedia.org/wikipedia/en/b/b9/Hangoverposter09.jpg");
        POSTERS.put("The Haunting of Hill House", "https://upload.wikimedia.org/wikipedia/en/thumb/9/92/The_Haunting_of_Hill_House.jpg/330px-The_Haunting_of_Hill_House.jpg");
        POSTERS.put("The Last of Us", "https://is1-ssl.mzstatic.com/image/thumb/Video123/v4/04/ec/2b/04ec2b7b-5a6e-32e5-258e-d3711fd943a8/pr_source.jpg/600x600bb.jpg");
        POSTERS.put("The Martian", "https://upload.wikimedia.org/wikipedia/en/c/cd/The_Martian_film_poster.jpg");
        POSTERS.put("The Pursuit of Happyness", "https://upload.wikimedia.org/wikipedia/en/8/81/Poster-pursuithappyness.jpg");
        POSTERS.put("The Shawshank Redemption", "https://upload.wikimedia.org/wikipedia/en/8/81/ShawshankRedemptionMoviePoster.jpg");
        POSTERS.put("The Shining", "https://upload.wikimedia.org/wikipedia/en/1/1d/The_Shining_%281980%29_U.K._release_poster_-_The_tide_of_terror_that_swept_America_IS_HERE.jpg");
        POSTERS.put("The Terror", "https://upload.wikimedia.org/wikipedia/en/thumb/c/ca/The-Terror-TV.png/330px-The-Terror-TV.png");
        POSTERS.put("The Wire", "https://upload.wikimedia.org/wikipedia/commons/thumb/7/7f/The_Wire_logo.svg/330px-The_Wire_logo.svg.png");
        POSTERS.put("The Witcher", "https://upload.wikimedia.org/wikipedia/en/thumb/0/05/The_Witcher_Logo.png/330px-The_Witcher_Logo.png");
        POSTERS.put("Top Gun: Maverick", "https://upload.wikimedia.org/wikipedia/en/1/13/Top_Gun_Maverick_Poster.jpg");
        POSTERS.put("V for Vendetta", "https://upload.wikimedia.org/wikipedia/en/9/9f/Vforvendettamov.jpg");
        POSTERS.put("Westworld", "https://upload.wikimedia.org/wikipedia/en/thumb/e/eb/Westworld_%28TV_series%29_title_card.jpg/330px-Westworld_%28TV_series%29_title_card.jpg");
    }
}
