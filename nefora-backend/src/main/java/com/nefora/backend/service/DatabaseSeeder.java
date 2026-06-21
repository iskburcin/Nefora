package com.nefora.backend.service;

import com.nefora.backend.entity.*;
import com.nefora.backend.repository.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
public class DatabaseSeeder implements CommandLineRunner {

    private static final Logger logger = LogManager.getLogger(DatabaseSeeder.class);

    private final ExerciseCategoryRepository categoryRepository;
    private final CategoryTranslationRepository categoryTranslationRepository;
    private final ExerciseItemRepository exerciseItemRepository;
    private final ExerciseItemTranslationRepository exerciseItemTranslationRepository;
    private final BreathPatternRepository patternRepository;
    private final PatternTranslationRepository patternTranslationRepository;
    private final TongueTwisterRepository twisterRepository;
    private final AchievementRepository achievementRepository;

    public DatabaseSeeder(ExerciseCategoryRepository categoryRepository,
                          CategoryTranslationRepository categoryTranslationRepository,
                          ExerciseItemRepository exerciseItemRepository,
                          ExerciseItemTranslationRepository exerciseItemTranslationRepository,
                          BreathPatternRepository patternRepository,
                          PatternTranslationRepository patternTranslationRepository,
                          TongueTwisterRepository twisterRepository,
                          AchievementRepository achievementRepository) {
        this.categoryRepository = categoryRepository;
        this.categoryTranslationRepository = categoryTranslationRepository;
        this.exerciseItemRepository = exerciseItemRepository;
        this.exerciseItemTranslationRepository = exerciseItemTranslationRepository;
        this.patternRepository = patternRepository;
        this.patternTranslationRepository = patternTranslationRepository;
        this.twisterRepository = twisterRepository;
        this.achievementRepository = achievementRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        logger.info("Starting database seeding check...");
        seedDatabase();
        logger.info("Database seeding check complete.");
    }

    @Transactional
    public void seedDatabase() {
        // 1. Seed Exercise Categories
        seedCategory("ARTICULATION", "mic", 1);
        seedCategory("BREATH", "wind", 2);
        seedCategory("RESONANCE", "volume-2", 3);
        seedCategory("LIP", "mouth", 4);
        seedCategory("TONGUE", "activity", 5);
        seedCategory("JAW", "smile", 6);
        seedCategory("VOCAL_TRANSITIONS", "repeat", 7);
        seedCategory("SPEED_CLARITY", "zap", 8);

        // Fetch categories to bind exercises
        ExerciseCategory artCat = categoryRepository.findByCode("ARTICULATION").orElseThrow();
        ExerciseCategory breathCat = categoryRepository.findByCode("BREATH").orElseThrow();
        ExerciseCategory resCat = categoryRepository.findByCode("RESONANCE").orElseThrow();
        ExerciseCategory lipCat = categoryRepository.findByCode("LIP").orElseThrow();
        ExerciseCategory tongueCat = categoryRepository.findByCode("TONGUE").orElseThrow();
        ExerciseCategory jawCat = categoryRepository.findByCode("JAW").orElseThrow();
        ExerciseCategory vocalCat = categoryRepository.findByCode("VOCAL_TRANSITIONS").orElseThrow();
        ExerciseCategory speedCat = categoryRepository.findByCode("SPEED_CLARITY").orElseThrow();

        // 2. Seed Exercise Items & Translations
        seedExerciseItem(artCat, "LIP_TRILL", Difficulty.BEGINNER, ExecutionMode.TIME, 60, 0, "mouth", 1, "lip_trill_target");
        seedExerciseItemTranslation("LIP_TRILL", "en", "Lip Trills", "Relieve muscle tension in lips.", "Blow air gently through closed lips to create a motor-like vibration.");
        seedExerciseItemTranslation("LIP_TRILL", "tr", "Dudak Trili", "Dudaklardaki kas gerginliğini gevşetir.", "Dudaklarınızı gevşekçe kapatıp motor sesi gibi titreştirerek nefesinizi üfleyin.");

        seedExerciseItem(artCat, "JAW_RELEASE", Difficulty.BEGINNER, ExecutionMode.REPS, 10, 10, "smile", 2, "jaw_target");
        seedExerciseItemTranslation("JAW_RELEASE", "en", "Jaw Release", "Releases jaw joint stiffness.", "Gently open and close your mouth, sliding the jaw slightly side to side.");
        seedExerciseItemTranslation("JAW_RELEASE", "tr", "Çene Gevşetme", "Çene eklemi sertliğini giderir.", "Ağzınızı yavaşça açıp kapatın ve çenenizi hafifçe iki yana hareket ettirin.");

        seedExerciseItem(breathCat, "DIAPHRAGM_PULSE", Difficulty.INTERMEDIATE, ExecutionMode.TIME, 45, 0, "activity", 1, "diaphragm_target");
        seedExerciseItemTranslation("DIAPHRAGM_PULSE", "en", "Diaphragmatic Pulsing", "Engages and strengthens the diaphragm.", "Pant lightly through your mouth, focusing on rapid expansion and contraction of your belly.");
        seedExerciseItemTranslation("DIAPHRAGM_PULSE", "tr", "Diyafram Darbeleri", "Diyafram kasını etkinleştirir ve güçlendirir.", "Ağzınızdan hafifçe soluyarak karnınızın hızlıca şişip inmesine odaklanın.");

        seedExerciseItem(resCat, "HUMMING", Difficulty.BEGINNER, ExecutionMode.TIME, 90, 0, "music", 1, "vocal_target");
        seedExerciseItemTranslation("HUMMING", "en", "Humming Warm-up", "Activates facial resonance.", "Produce a continuous 'Mmm' sound, feeling the vibrations around your lips and nose.");
        seedExerciseItemTranslation("HUMMING", "tr", "Mırıldanma Egzersizi", "Yüz rezonansını etkinleştirir.", "Dudaklarınız ve burnunuz etrafındaki titreşimleri hissederek sürekli bir 'Mmm' sesi çıkarın.");

        // Lip
        seedExerciseItem(lipCat, "LIP_POUT", Difficulty.BEGINNER, ExecutionMode.REPS, 30, 10, "mouth", 1, "lip_target");
        seedExerciseItemTranslation("LIP_POUT", "en", "Lip Pouting", "Improves muscle tone around the lips.", "Protrude your lips forward into a pout, hold for 3 seconds, then release.");
        seedExerciseItemTranslation("LIP_POUT", "tr", "Dudak Büzme", "Dudak çevresindeki kas tonusunu geliştirir.", "Dudaklarınızı öne doğru büzün, 3 saniye tutun ve ardından gevşetin.");

        // Tongue
        seedExerciseItem(tongueCat, "TONGUE_STRETCH", Difficulty.BEGINNER, ExecutionMode.REPS, 40, 8, "activity", 1, "tongue_target");
        seedExerciseItemTranslation("TONGUE_STRETCH", "en", "Tongue Stretch", "Increases tongue flexibility.", "Extend your tongue straight out as far as possible, hold for 5 seconds, then retract.");
        seedExerciseItemTranslation("TONGUE_STRETCH", "tr", "Dil Esnetme", "Dil esnekliğini artırır.", "Dilinizi mümkün olduğunca dışarı doğru uzatın, 5 saniye tutun ve geri çekin.");

        // Jaw
        seedExerciseItem(jawCat, "JAW_STRETCH", Difficulty.BEGINNER, ExecutionMode.REPS, 30, 5, "smile", 1, "jaw_target");
        seedExerciseItemTranslation("JAW_STRETCH", "en", "Jaw Stretch", "Reduces temporomandibular joint tightness.", "Open your mouth wide as if yawning, hold for 5 seconds, and gently close.");
        seedExerciseItemTranslation("JAW_STRETCH", "tr", "Çene Esnetme", "Çene eklemi sıkılığını azaltır.", "Esnermiş gibi ağzınızı iyice açın, 5 saniye basılı tutun ve yavaşça kapatın.");

        // Vocal Transitions
        seedExerciseItem(vocalCat, "SIREN_GLIDE", Difficulty.INTERMEDIATE, ExecutionMode.TIME, 60, 0, "repeat", 1, "vocal_chords");
        seedExerciseItemTranslation("SIREN_GLIDE", "en", "Vocal Siren Glides", "Smooth transitions between registers.", "Glide from your lowest comfortable pitch to your highest pitch and back down like a siren.");
        seedExerciseItemTranslation("SIREN_GLIDE", "tr", "Ses Sireni", "Ses aralıkları arasında pürüzsüz geçişler.", "En düşük perdeden en yüksek perdeye doğru kayarak bir siren sesi çıkarın ve tekrar aşağı inin.");

        // Speed Clarity
        seedExerciseItem(speedCat, "SPEED_DRILL_1", Difficulty.INTERMEDIATE, ExecutionMode.TIME, 45, 0, "zap", 1, "articulators");
        seedExerciseItemTranslation("SPEED_DRILL_1", "en", "Plosive Speed Drill", "Increases speed of plosive consonant production.", "Repeat 'Pa-Ta-Ka' as quickly and clearly as possible on a single breath.");
        seedExerciseItemTranslation("SPEED_DRILL_1", "tr", "Patlamalı Hız Egzersizi", "Patlamalı ünsüzlerin telaffuz hızını artırır.", "Tek bir nefeste 'Pa-Ta-Ka' hecelerini olabildiğince hızlı ve net bir şekilde tekrarlayın.");

        // Update category exercise counts
        artCat.setExerciseCount(2);
        breathCat.setExerciseCount(1);
        resCat.setExerciseCount(1);
        lipCat.setExerciseCount(1);
        tongueCat.setExerciseCount(1);
        jawCat.setExerciseCount(1);
        vocalCat.setExerciseCount(1);
        speedCat.setExerciseCount(1);
        categoryRepository.save(artCat);
        categoryRepository.save(breathCat);
        categoryRepository.save(resCat);
        categoryRepository.save(lipCat);
        categoryRepository.save(tongueCat);
        categoryRepository.save(jawCat);
        categoryRepository.save(vocalCat);
        categoryRepository.save(speedCat);

        // 3. Seed Breath Patterns & Translations
        seedPattern("BOX_BREATHING", 4, 4, 4, 4, 10, Difficulty.BEGINNER, FocusTag.FOCUS, true, true);
        seedPatternTranslation("BOX_BREATHING", "en", "Box Breathing", "Equal ratios for balance and nervous system calming.");
        seedPatternTranslation("BOX_BREATHING", "tr", "Kare Nefesi", "Sinir sistemini dengelemek ve sakinleştirmek için eşit oranlar.");

        seedPattern("RELAX_478", 4, 7, 8, 0, 8, Difficulty.INTERMEDIATE, FocusTag.RELAX, true, true);
        seedPatternTranslation("RELAX_478", "en", "4-7-8 Relaxation", "Extended exhale for deep physical rest.");
        seedPatternTranslation("RELAX_478", "tr", "4-7-8 Gevşeme Nefesi", "Derin fiziksel dinlenme için uzatılmış nefes verme süresi.");

        // 4. Seed Tongue Twisters (Directly in-table language property)
        seedTwister("She sells seashells by the seashore.", "en", Difficulty.BEGINNER, "s, sh", 6, 10);
        seedTwister("Peter Piper picked a peck of pickled peppers.", "en", Difficulty.INTERMEDIATE, "p", 8, 12);
        seedTwister("Şu köşe yaz köşesi, şu köşe kış köşesi, ortada su şişesi.", "tr", Difficulty.BEGINNER, "ş, s", 11, 15);
        seedTwister("Bir berber bir berbere bre berber beri gel beraber bir berber dükkanı açalım demiş.", "tr", Difficulty.INTERMEDIATE, "b, r", 15, 18);

        // 5. Seed Achievements
        seedAchievement("FIRST_BREATH", AchievementCategory.SESSION_COUNT, 1, "First Breath", "First breath session logged", "Nefes Başlangıcı", "İlk nefes egzersizi tamamlandı", "award");
        seedAchievement("STREAK_3", AchievementCategory.STREAK, 3, "3-Day Streak", "Practiced 3 days in a row", "3 Günlük Seri", "Üst üste 3 gün pratik yapıldı", "zap");
        seedAchievement("STREAK_7", AchievementCategory.STREAK, 7, "7-Day Streak", "Practiced 7 days in a row", "7 Günlük Seri", "Üst üste 7 gün pratik yapıldı", "trending-up");
        seedAchievement("MINUTES_30", AchievementCategory.TRAINING_TIME, 30, "Dedicated Learner", "Logged 30 minutes of voice training", "Kararlı Öğrenci", "30 dakika ses pratiği tamamlandı", "clock");
    }

    private void seedCategory(String code, String icon, int order) {
        Optional<ExerciseCategory> catOpt = categoryRepository.findByCode(code);
        if (catOpt.isEmpty()) {
            ExerciseCategory cat = new ExerciseCategory();
            cat.setCode(code);
            cat.setIconName(icon);
            cat.setSortOrder(order);
            cat.setExerciseCount(0);
            cat.setActive(true);
            ExerciseCategory saved = categoryRepository.save(cat);

            // Add translations
            if (code.equals("ARTICULATION")) {
                saveCategoryTranslation(saved, "en", "Articulation Precision", "Exercises focused on precision and clarity of speaking.");
                saveCategoryTranslation(saved, "tr", "Artikülasyon Hassasiyeti", "Konuşmanın netliği ve hassasiyetine odaklanan egzersizler.");
            } else if (code.equals("BREATH")) {
                saveCategoryTranslation(saved, "en", "Breath Control", "Exercises focusing on capacity, speed, and diaphragmatic support.");
                saveCategoryTranslation(saved, "tr", "Nefes Kontrolü", "Kapasite, hız ve diyafram desteğine odaklanan egzersizler.");
            } else if (code.equals("RESONANCE")) {
                saveCategoryTranslation(saved, "en", "Resonance Control", "Exercises targeting vocal register mixing and masks projection.");
                saveCategoryTranslation(saved, "tr", "Rezonans Kontrolü", "Ses kaydı karışımı ve maske projeksiyonunu hedefleyen egzersizler.");
            } else if (code.equals("LIP")) {
                saveCategoryTranslation(saved, "en", "Lip Exercises", "Exercises to strengthen and increase flexibility of your lips.");
                saveCategoryTranslation(saved, "tr", "Dudak Egzersizleri", "Dudaklarınızı güçlendirmek ve esnekliğini artırmak için egzersizler.");
            } else if (code.equals("TONGUE")) {
                saveCategoryTranslation(saved, "en", "Tongue Exercises", "Exercises to refine tongue posture and articulation.");
                saveCategoryTranslation(saved, "tr", "Dil Egzersizleri", "Dil duruşunu ve eklemlenmesini geliştirmek için egzersizler.");
            } else if (code.equals("JAW")) {
                saveCategoryTranslation(saved, "en", "Jaw Mobility", "Exercises to release tension and improve jaw range of motion.");
                saveCategoryTranslation(saved, "tr", "Çene Hareketliliği", "Gerginliği serbest bırakmak ve çene hareket aralığını geliştirmek için egzersizler.");
            } else if (code.equals("VOCAL_TRANSITIONS")) {
                saveCategoryTranslation(saved, "en", "Vocal Transitions", "Exercises for smooth pitch changes and register switches.");
                saveCategoryTranslation(saved, "tr", "Ses Geçişleri", "Pürüzsüz perde değişiklikleri ve ses geçişleri için egzersizler.");
            } else if (code.equals("SPEED_CLARITY")) {
                saveCategoryTranslation(saved, "en", "Speed & Clarity Drills", "Drills designed for fast and intelligible speaking.");
                saveCategoryTranslation(saved, "tr", "Hız ve Netlik Egzersizleri", "Hızlı ve anlaşılır konuşma için tasarlanmış egzersizler.");
            }
            logger.info("Seeded Category: {}", code);
        }
    }

    private void saveCategoryTranslation(ExerciseCategory category, String locale, String name, String desc) {
        CategoryTranslation translation = new CategoryTranslation();
        translation.setCategory(category);
        translation.setLocale(locale);
        translation.setName(name);
        translation.setDescription(desc);
        categoryTranslationRepository.save(translation);
    }

    private void seedExerciseItem(ExerciseCategory category, String code, Difficulty diff, ExecutionMode mode,
                                  int defaultDuration, int defaultReps, String icon, int sortOrder, String targetMuscles) {
        Optional<ExerciseItem> itemOpt = exerciseItemRepository.findByCode(code);
        if (itemOpt.isEmpty()) {
            ExerciseItem item = new ExerciseItem();
            item.setCategory(category);
            item.setCode(code);
            item.setDifficulty(diff);
            item.setExecutionMode(mode);
            item.setDefaultDurationSeconds(defaultDuration);
            item.setDefaultReps(defaultReps);
            item.setIconName(icon);
            item.setSortOrder(sortOrder);
            item.setTargetMuscles(targetMuscles);
            item.setActive(true);
            exerciseItemRepository.save(item);
            logger.info("Seeded ExerciseItem: {}", code);
        }
    }

    private void seedExerciseItemTranslation(String code, String locale, String name, String desc, String instruction) {
        ExerciseItem item = exerciseItemRepository.findByCode(code).orElseThrow();
        Optional<ExerciseItemTranslation> transOpt = exerciseItemTranslationRepository.findByExerciseItemAndLocale(item, locale);
        if (transOpt.isEmpty()) {
            ExerciseItemTranslation translation = new ExerciseItemTranslation();
            translation.setExerciseItem(item);
            translation.setLocale(locale);
            translation.setName(name);
            translation.setDescription(desc);
            translation.setInstructionText(instruction);
            exerciseItemTranslationRepository.save(translation);
        }
    }

    private void seedPattern(String code, int inhale, int holdFull, int exhale, int holdEmpty, int cycles,
                             Difficulty diff, FocusTag focus, boolean metronome, boolean audioGuidance) {
        Optional<BreathPattern> patternOpt = patternRepository.findByCode(code);
        if (patternOpt.isEmpty()) {
            BreathPattern bp = new BreathPattern();
            bp.setCode(code);
            bp.setInhaleSeconds(inhale);
            bp.setHoldFullSeconds(holdFull);
            bp.setExhaleSeconds(exhale);
            bp.setHoldEmptySeconds(holdEmpty);
            bp.setTotalCycles(cycles);
            bp.setDifficulty(diff);
            bp.setFocusTag(focus);
            bp.setMetronomeEnabled(metronome);
            bp.setAudioGuidanceEnabled(audioGuidance);
            bp.setActive(true);
            patternRepository.save(bp);
            logger.info("Seeded BreathPattern: {}", code);
        }
    }

    private void seedPatternTranslation(String code, String locale, String name, String subtitle) {
        BreathPattern bp = patternRepository.findByCode(code).orElseThrow();
        Optional<PatternTranslation> transOpt = patternTranslationRepository.findByPatternAndLocale(bp, locale);
        if (transOpt.isEmpty()) {
            PatternTranslation translation = new PatternTranslation();
            translation.setPattern(bp);
            translation.setLocale(locale);
            translation.setName(name);
            translation.setSubtitle(subtitle);
            patternTranslationRepository.save(translation);
        }
    }

    private void seedTwister(String text, String language, Difficulty diff, String targetLetters, int wordCount, int duration) {
        Optional<TongueTwister> twisterOpt = twisterRepository.findByTextAndLanguage(text, language);
        if (twisterOpt.isEmpty()) {
            TongueTwister t = new TongueTwister();
            t.setText(text);
            t.setLanguage(language);
            t.setDifficulty(diff);
            t.setTargetLetters(targetLetters);
            t.setWordCount(wordCount);
            t.setEstimatedDurationSeconds(duration);
            t.setActive(true);
            twisterRepository.save(t);
            logger.info("Seeded TongueTwister: {} ({})", text, language);
        }
    }

    private void seedAchievement(String code, AchievementCategory category, int threshold,
                                 String titleEn, String descEn, String titleTr, String descTr, String icon) {
        Optional<Achievement> achOpt = achievementRepository.findByCode(code);
        if (achOpt.isEmpty()) {
            Achievement ach = new Achievement();
            ach.setCode(code);
            ach.setCategory(category);
            ach.setThresholdValue(threshold);
            ach.setTitleEn(titleEn);
            ach.setDescriptionEn(descEn);
            ach.setTitleTr(titleTr);
            ach.setDescriptionTr(descTr);
            ach.setIconName(icon);
            achievementRepository.save(ach);
            logger.info("Seeded Achievement: {}", code);
        }
    }
}
