/* ============================================================================
   EduQuest Bilingual Support (English & Tamil / தமிழ்)
   ============================================================================ */
(function () {
    const translations = {
        en: {
            brand_name: 'EduQuest',
            brand_tagline: 'Learn, Play, Grow!',
            nav_home: 'Home',
            nav_about: 'About',
            nav_courses: 'Courses',
            nav_features: 'Features',
            nav_contact: 'Contact',
            nav_login: 'Login',
            nav_register: 'Register',
            nav_dashboard: 'Dashboard',
            nav_lessons: 'Lessons',
            nav_quizzes: 'Quizzes',
            nav_rewards: 'Rewards',
            nav_leaderboard: 'Leaderboard',
            nav_progress: 'Progress',
            nav_logout: 'Logout',
            nav_admin: 'Admin',
            hero_badge: 'Gamified Rural Education Platform',
            hero_title: 'Learn, Play, Grow with EduQuest!',
            hero_subtitle: 'Empowering rural students with bilingual lessons, interactive quizzes, achievement badges, and live progress tracking — designed for clarity on any screen.',
            hero_cta_start: 'Start Learning Free',
            hero_cta_courses: 'Explore Subjects',
            section_about_title: 'About EduQuest',
            section_about_lead: 'EduQuest bridges the digital learning gap for rural students through simple, structured, game-inspired education in both English and Tamil.',
            section_subjects_title: 'Featured Subjects',
            section_subjects_sub: 'Core school subjects crafted with practical rural-life examples and interactive quizzes.',
            section_features_title: 'Why Students & Teachers Love EduQuest',
            section_how_title: 'How EduQuest Works',
            section_stats_title: 'Student Success Snapshot',
            section_stats_note: 'Sample demonstration statistics loaded live from the EduQuest MySQL database.',
            step1_title: 'Create Your Account',
            step1_desc: 'Register as a Student or Teacher in under a minute using simple forms.',
            step2_title: 'Explore Lessons',
            step2_desc: 'Read clear bilingual notes, mark completed lessons, and continue where you stopped.',
            step3_title: 'Take Interactive Quizzes',
            step3_desc: 'Answer multiple-choice questions and receive instant scores with explanations.',
            step4_title: 'Earn Badges & Climb',
            step4_desc: 'Collect XP points, unlock achievement badges, and celebrate progress on the leaderboard.',
            feat1_title: 'Gamified Rewards',
            feat1_desc: 'Points, levels, streaks, and badges turn daily studying into an exciting quest.',
            feat2_title: 'Bilingual (EN / தமிழ்)',
            feat2_desc: 'Switch effortlessly between simple English and Tamil across the platform.',
            feat3_title: 'Instant Quiz Feedback',
            feat3_desc: 'Automatic evaluation with clear explanations helps students learn from mistakes.',
            feat4_title: 'Teacher Analytics',
            feat4_desc: 'Educators manage lessons, quizzes, and track student progress reports in one place.',
            feat5_title: 'Mobile & Low-Bandwidth',
            feat5_desc: 'Clean lightweight pages load smoothly on phones, tablets, and rural connections.',
            feat6_title: 'Secure Role Access',
            feat6_desc: 'Protected dashboards powered by Spring Security and BCrypt password hashing.',
            stat_students: 'Active Students (Sample)',
            stat_teachers: 'Educators (Sample)',
            stat_subjects: 'Core Subjects',
            stat_lessons: 'Interactive Lessons',
            stat_quizzes: 'Practice Quizzes',
            stat_avg_score: 'Avg. Quiz Score',
            login_title: 'Welcome Back to EduQuest',
            login_sub: 'Sign in to continue your learning quest.',
            register_title: 'Join EduQuest Today',
            register_sub: 'Create your free Student or Teacher account.',
            btn_login: 'Login',
            btn_register: 'Create Account',
            btn_view_lessons: 'View Lessons',
            btn_submit: 'Submit',
            btn_save: 'Save Changes',
            btn_cancel: 'Cancel',
            btn_search: 'Search',
            btn_continue: 'Continue Learning',
            btn_complete_lesson: 'Mark as Completed',
            btn_start_quiz: 'Start Quiz',
            footer_tagline: 'Making quality, joyful education accessible for every rural learner in English and Tamil.',
            footer_links: 'Quick Links',
            footer_contact: 'Contact Info',
            footer_rights: '© 2026 EduQuest — Gamified Learning Platform for Rural Education.',
            no_records: 'No matching records found.',
            loading: 'Loading...',
            contact_title: 'Contact EduQuest',
            contact_sub: 'Questions, school onboarding inquiries, or feedback? Send us a message.'
        },
        ta: {
            brand_name: 'EduQuest',
            brand_tagline: 'கற்றுக்கொள், விளையாடு, வளர்!',
            nav_home: 'முகப்பு',
            nav_about: 'எங்களைப் பற்றி',
            nav_courses: 'பாடங்கள்',
            nav_features: 'சிறப்பம்சங்கள்',
            nav_contact: 'தொடர்பு',
            nav_login: 'உள்நுழைவு',
            nav_register: 'பதிவு செய்',
            nav_dashboard: 'முகப்புப்பலகை',
            nav_lessons: 'பாடப்பொருள்',
            nav_quizzes: 'வினாடி-வினா',
            nav_rewards: 'பரிசுகள்',
            nav_leaderboard: 'தரவரிசை',
            nav_progress: 'முன்னேற்றம்',
            nav_logout: 'வெளியேறு',
            nav_admin: 'நிர்வாகம்',
            hero_badge: 'விளையாட்டு வழி கிராமப்புற கல்வி தளம்',
            hero_title: 'EduQuest உடன் கற்றுக்கொள், விளையாடு, வளர்!',
            hero_subtitle: 'ஆங்கிலம் மற்றும் தமிழில் எளிய பாடங்கள், வினாடி-வினாக்கள், சாதனைப் பதக்கங்கள் மற்றும் நேரடி முன்னேற்றக் கண்காணிப்புடன் கிராமப்புற மாணவர்களுக்கான கல்வி தளம்.',
            hero_cta_start: 'இலவசமாகத் தொடங்குங்கள்',
            hero_cta_courses: 'பாடங்களைப் பார்க்க',
            section_about_title: 'EduQuest பற்றி',
            section_about_lead: 'கிராமப்புற மாணவர்களுக்கான டிஜிட்டல் கல்வி இடைவெளியை எளிய, தமிழ் மற்றும் ஆங்கில வழி விளையாட்டு முறையில் EduQuest நிரப்புகிறது.',
            section_subjects_title: 'சிறப்பு பாடங்கள்',
            section_subjects_sub: 'நடைமுறை உதாரணங்களுடனும் வினாடி-வினாக்களுடனும் உருவாக்கப்பட்ட முக்கிய பள்ளி பாடங்கள்.',
            section_features_title: 'EduQuest-இன் முக்கிய சிறப்பம்சங்கள்',
            section_how_title: 'EduQuest எவ்வாறு செயல்படுகிறது',
            section_stats_title: 'மாணவர் வெற்றிப் புள்ளிவிவரம்',
            section_stats_note: 'MySQL தரவுத்தளத்திலிருந்து பெறப்பட்ட மாதிரி செயல்விளக்கத் தரவு.',
            step1_title: 'கணக்கை உருவாக்கவும்',
            step1_desc: 'மாணவர் அல்லது ஆசிரியராக ஒரு நிமிடத்தில் பதிவு செய்யவும்.',
            step2_title: 'பாடங்களைப் படியுங்கள்',
            step2_desc: 'எளிய குறிப்புகளைப் படித்து முடித்த பாடங்களைக் குறிக்கவும்.',
            step3_title: 'வினாடி-வினா எழுதுங்கள்',
            step3_desc: 'பல்வேறு தேர்வு கேள்விகளுக்கு பதிலளித்து உடனடி மதிப்பெண் பெறுங்கள்.',
            step4_title: 'பதக்கங்கள் & தரவரிசை',
            step4_desc: 'புள்ளிகள் சேர்த்து பதக்கங்களைப் பெற்று தரவரிசைப் பட்டியலில் முன்னேறுங்கள்.',
            feat1_title: 'விளையாட்டு பரிசுகள்',
            feat1_desc: 'புள்ளிகள், நிலைகள் மற்றும் பதக்கங்கள் படிப்பை சுவாரசியமாக்குகின்றன.',
            feat2_title: 'இருமொழி (EN / தமிழ்)',
            feat2_desc: 'ஆங்கிலம் மற்றும் தமிழில் எளிதாக மாற்றிக்கொண்டு படிக்கலாம்.',
            feat3_title: 'உடனடி வினாடி-வினா முடிவு',
            feat3_desc: 'தானியங்கி மதிப்பீடும் தெளிவான விளக்கங்களும் உதவுகின்றன.',
            feat4_title: 'ஆசிரியர் பகுப்பாய்வு',
            feat4_desc: 'பாடங்கள், வினாடி-வினாக்கள் மற்றும் மாணவர் முன்னேற்றத்தை எளிதில் நிர்வகிக்கலாம்.',
            feat5_title: 'குறைந்த இணைய வேகத்திற்கேற்றது',
            feat5_desc: 'கைபேசி மற்றும் கணினிகளில் விரைவாக இயங்கும்.',
            feat6_title: 'பாதுகாப்பான அணுகல்',
            feat6_desc: 'Spring Security மற்றும் BCrypt மூலம் பாதுகாக்கப்பட்ட கணக்குகள்.',
            stat_students: 'மாணவர்கள் (மாதிரி)',
            stat_teachers: 'ஆசிரியர்கள் (மாதிரி)',
            stat_subjects: 'பாடங்கள்',
            stat_lessons: 'கற்றல் பாடங்கள்',
            stat_quizzes: 'வினாடி-வினாக்கள்',
            stat_avg_score: 'சராசரி மதிப்பெண்',
            login_title: 'EduQuest-க்கு மீண்டும் வருக',
            login_sub: 'உங்கள் கற்றல் பயணத்தைத் தொடர உள்நுழையவும்.',
            register_title: 'EduQuest-இல் சேருங்கள்',
            register_sub: 'இலவச மாணவர் அல்லது ஆசிரியர் கணக்கை உருவாக்கவும்.',
            btn_login: 'உள்நுழைவு',
            btn_register: 'கணக்கை உருவாக்கு',
            btn_view_lessons: 'பாடங்களைப் பார்',
            btn_submit: 'சமர்ப்பி',
            btn_save: 'சேமி',
            btn_cancel: 'ரத்து செய்',
            btn_search: 'தேடு',
            btn_continue: 'கற்றலைத் தொடர்',
            btn_complete_lesson: 'முடித்ததாகக் குறி',
            btn_start_quiz: 'வினாடி-வினா தொடங்கு',
            footer_tagline: 'ஒவ்வொரு கிராமப்புற மாணவருக்கும் தரமான, மகிழ்ச்சியான கல்வி.',
            footer_links: 'விரைவு இணைப்புகள்',
            footer_contact: 'தொடர்பு விவரம்',
            footer_rights: '© 2026 EduQuest — கிராமப்புற கல்விக்கான விளையாட்டு கற்றல் தளம்.',
            no_records: 'பொருத்தமான பதிவுகள் கிடைக்கவில்லை.',
            loading: 'ஏற்றப்படுகிறது...',
            contact_title: 'EduQuest-ஐ தொடர்பு கொள்ள',
            contact_sub: 'கேள்விகள் அல்லது கருத்துக்களை எங்களுக்கு அனுப்பவும்.'
        }
    };

    function getLang() {
        return localStorage.getItem(window.EDUQUEST_CONFIG.LANG_KEY) || 'en';
    }

    function setLang(lang) {
        const chosen = lang === 'ta' ? 'ta' : 'en';
        localStorage.setItem(window.EDUQUEST_CONFIG.LANG_KEY, chosen);
        document.documentElement.lang = chosen;
        applyTranslations();
        window.dispatchEvent(new CustomEvent('eduquest:lang-changed', { detail: { lang: chosen } }));
    }

    function t(key, fallback) {
        const lang = getLang();
        return (translations[lang] && translations[lang][key]) || (translations.en && translations.en[key]) || fallback || key;
    }

    function applyTranslations() {
        const lang = getLang();
        document.querySelectorAll('[data-i18n]').forEach(el => {
            const key = el.getAttribute('data-i18n');
            if (translations[lang] && translations[lang][key]) {
                el.textContent = translations[lang][key];
            }
        });
        document.querySelectorAll('[data-i18n-placeholder]').forEach(el => {
            const key = el.getAttribute('data-i18n-placeholder');
            if (translations[lang] && translations[lang][key]) {
                el.setAttribute('placeholder', translations[lang][key]);
            }
        });
        document.querySelectorAll('.lang-switch button').forEach(btn => {
            btn.classList.toggle('active', btn.dataset.lang === lang);
            btn.setAttribute('aria-pressed', btn.dataset.lang === lang ? 'true' : 'false');
        });
    }

    function localizedField(obj, enField, taField) {
        if (!obj) return '';
        return (getLang() === 'ta' && obj[taField]) ? obj[taField] : (obj[enField] || '');
    }

    window.EduI18n = { getLang, setLang, t, applyTranslations, localizedField };
})();
