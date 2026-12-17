package com.example.ui.i18n

import com.example.data.local.entity.TargetPeriodType

object HindiPlannerStrings : PlannerStrings {
    override val language: AppLanguage = AppLanguage.HINDI

    // Main Module & 7 Submodules
    override val navPlanner: String = "प्लानर"
    override val screenTitlePlanner: String = "क्रिएटर प्लानर स्टूडियो"
    override val plannerSubtitle: String = "कैलेंडर, मल्टी-प्लेटफ़ॉर्म पब्लिशिंग, परफॉर्मेंस और लक्ष्य"
    override val subOverview: String = "ओवरव्यू"
    override val subCalendar: String = "कैलेंडर"
    override val subVideoManager: String = "वीडियो मैनेजर"
    override val subPerformance: String = "परफॉर्मेंस"
    override val subPlatformIntelligence: String = "प्लेटफ़ॉर्म डेटा"
    override val subRecommendations: String = "सुझाव"
    override val subTargetsQueues: String = "लक्ष्य व कतार"

    // Reminder Strip & Actions
    override val reminderOverdueBanner: (Int) -> String = { count ->
        "$count अपलोड / कार्य समय से पीछे (Overdue) हैं — समीक्षा या रीशेड्यूल करें"
    }
    override val reminderPendingTodayBanner: (Int) -> String = { count ->
        "आज के लिए $count लंबित अपलोड / शेड्यूल कार्य बाकी हैं"
    }
    override val addMasterVideo: String = "नया वीडियो जोड़ें"
    override val addCalendarTask: String = "कैलेंडर शेड्यूल जोड़ें"
    override val addPlatformPublish: String = "प्लेटफ़ॉर्म अपलोड जोड़ें"
    override val updatePerformanceAction: String = "परफॉर्मेंस अपडेट करें"
    override val addTargetAction: String = "लक्ष्य सेट करें"
    override val addTrendAction: String = "ट्रेंड रिसर्च जोड़ें"
    override val importFromExisting: String = "सेव किए गए आइडिया/शीर्षक से बनाएं"
    override val rescheduleAction: String = "रीशेड्यूल करें"
    override val markPublishedAction: String = "प्रकाशित कन्फर्म करें"
    override val confirmPublishTitle: String = "प्रकाशन कन्फर्म करें"
    override val confirmPublishMessage: (String, String) -> String = { title, platform ->
        "क्या आप कन्फर्म करते हैं कि \"$title\" को $platform पर प्रकाशित कर दिया गया है?"
    }
    override val confirmPublishButton: String = "हाँ, प्रकाशित हुआ"
    override val deleteConfirmTitle: String = "हटाने की पुष्टि करें"
    override val deleteConfirmMessage: (String) -> String = { name ->
        "क्या आप वाकई \"$name\" को हटाना चाहते हैं?"
    }

    // 1. Creator Overview
    override val overviewUniqueVsUploadsBannerTitle: String = "अद्वितीय वीडियो बनाम प्लेटफ़ॉर्म अपलोड"
    override val overviewUniqueVsUploadsBannerBody: (Int, Int) -> String = { uniqueCount, uploadCount ->
        "आपके पास $uniqueCount अद्वितीय मास्टर वीडियो हैं और विभिन्न प्लेटफ़ॉर्म पर कुल $uploadCount अपलोड रिकॉर्ड हैं।"
    }
    override val metricUniqueVideos: String = "कुल अद्वितीय वीडियो"
    override val metricPlatformUploads: String = "कुल प्लेटफ़ॉर्म अपलोड"
    override val metricPublishedUploads: String = "प्रकाशित अपलोड"
    override val metricScheduledUploads: String = "शेड्यूल वीडियो"
    override val metricInProduction: String = "प्रोडक्शन में"
    override val metricPendingVideos: String = "लंबित वीडियो"
    override val metricOverdueVideos: String = "ओवरड्यू वीडियो"
    override val metricTotalViews: String = "कुल व्यूज़"
    override val metricTotalLikes: String = "कुल लाइक्स"
    override val metricTotalComments: String = "कुल कमेंट्स"
    override val metricTodayTarget: String = "आज का अपलोड लक्ष्य"
    override val metricTodayCompleted: String = "आज पूरे अपलोड"
    override val metricRemainingToday: String = "शेष अपलोड"
    override val metricWeeklyProgress: String = "साप्ताहिक प्रगति"
    override val metricMonthlyProgress: String = "मासिक प्रगति"
    override val chartUploadDistributionTitle: String = "प्लेटफ़ॉर्म के अनुसार अपलोड"
    override val chartUploadDistributionSubtitle: String = "प्रत्येक प्लेटफ़ॉर्म पर स्वतंत्र अपलोड संख्या"
    override val chartStatusBreakdownTitle: String = "पब्लिशिंग स्थिति विभाजन"
    override val chartStatusBreakdownSubtitle: String = "ड्राफ्ट, शेड्यूल, पब्लिश और ओवरड्यू"
    override val targetRingsTitle: String = "अपलोड लक्ष्य प्रगति"
    override val targetRingsSubtitle: String = "दैनिक, साप्ताहिक और मासिक लक्ष्य ट्रैकिंग"

    // 2. Content Calendar
    override val calendarDaily: String = "दैनिक"
    override val calendarWeekly: String = "साप्ताहिक"
    override val calendarMonthly: String = "मासिक"
    override val calendarPrev: String = "पिछला"
    override val calendarNext: String = "अगला"
    override val calendarToday: String = "आज"
    override val calendarOverdueWarning: String = "समय बीत चुका — रीशेड्यूल या पूरा करें"
    override val calendarEmptyTitle: String = "इस अवधि में कोई शेड्यूल नहीं"
    override val calendarEmptySubtitle: String = "वीडियो निर्माण, स्क्रिप्ट, थंबनेल या अपलोड टास्क जोड़ें"
    override val filterPlatform: String = "प्लेटफ़ॉर्म"
    override val filterStatus: String = "स्थिति"
    override val filterPriority: String = "प्राथमिकता"
    override val filterCategory: String = "श्रेणी"
    override val filterDateWindow: String = "दिनांक चुनें"
    override val fieldVideoName: String = "वीडियो का नाम"
    override val fieldTopic: String = "मुख्य विषय (Topic)"
    override val fieldScheduledDate: String = "शेड्यूल दिनांक"
    override val fieldScheduledTime: String = "समय (जैसे 18:00)"
    override val fieldTaskType: String = "कार्य प्रकार"
    override val fieldPriority: String = "प्राथमिकता"
    override val fieldNotes: String = "नोट्स"
    override val dateToday: String = "आज"
    override val dateTomorrow: String = "कल"
    override val dateIn3Days: String = "+3 दिन"
    override val dateIn7Days: String = "+7 दिन"
    override val dateYesterdayOverdue: String = "बीता कल"

    override fun taskTypeLabel(raw: String): String = when (raw) {
        "Video Creation" -> "वीडियो निर्माण"
        "Research" -> "रिसर्च"
        "Script Writing" -> "स्क्रिप्ट लेखन"
        "Thumbnail Creation" -> "थंबनेल निर्माण"
        "Recording" -> "रिकॉर्डिंग"
        "Editing" -> "एडिटिंग"
        "Uploading" -> "अपलोडिंग"
        "Publishing" -> "पब्लिशिंग"
        else -> raw
    }

    override fun statusLabel(raw: String): String = when (raw) {
        "Idea" -> "आइडिया"
        "Planned" -> "योजनाबद्ध"
        "In Progress" -> "प्रगति पर"
        "Ready" -> "तैयार"
        "Scheduled" -> "शेड्यूल"
        "Published" -> "प्रकाशित"
        "Pending" -> "लंबित"
        "Overdue" -> "ओवरड्यू"
        else -> raw
    }

    override fun priorityLabel(raw: String): String = when (raw) {
        "High" -> "उच्च"
        "Medium" -> "मध्यम"
        "Low" -> "कम"
        else -> raw
    }

    override fun formatLabel(raw: String): String = when (raw) {
        "Beginner Tutorial" -> "शुरुआती ट्यूटोरियल"
        "Advanced Tutorial" -> "एडवांस ट्यूटोरियल"
        "Step-by-Step Guide" -> "स्टेप-बाय-स्टेप गाइड"
        "Mistakes" -> "आम गलतियाँ"
        "Comparison" -> "तुलना वीडियो"
        "Problem Solving" -> "समस्या समाधान"
        "Latest Update" -> "ताज़ा अपडेट"
        "Case Study" -> "केस स्टडी"
        "Tips and Tricks" -> "टिप्स और ट्रिक्स"
        else -> raw
    }

    override fun videoTypeLabel(raw: String): String = when (raw) {
        "Long Video" -> "लॉन्ग वीडियो"
        "Short / Reel" -> "शॉर्ट / रील"
        "Tutorial" -> "ट्यूटोरियल"
        "Series" -> "सीरीज़"
        "Live" -> "लाइव"
        else -> raw
    }

    override fun trendStatusLabel(raw: String): String = when (raw) {
        "New" -> "नया"
        "Researching" -> "रिसर्च जारी"
        "Content Idea Created" -> "आइडिया बन गया"
        "Video Planned" -> "वीडियो प्लान्ड"
        "Completed" -> "पूर्ण"
        "Expired" -> "समाप्त"
        else -> raw
    }

    override fun targetPeriodLabel(period: TargetPeriodType): String = when (period) {
        TargetPeriodType.DAILY -> "दैनिक लक्ष्य"
        TargetPeriodType.WEEKLY -> "साप्ताहिक लक्ष्य"
        TargetPeriodType.MONTHLY -> "मासिक लक्ष्य"
    }

    // 3. Video Manager & Multi-Platform Publishing
    override val videoManagerEmptyTitle: String = "अभी कोई मास्टर वीडियो नहीं है"
    override val videoManagerEmptySubtitle: String = "एक मुख्य वीडियो बनाएं और उस पर अलग-अलग प्लेटफ़ॉर्म के स्वतंत्र अपलोड ट्रैक करें"
    override val createFromIdeaOption: String = "आइडिया बैंक से बनाएं"
    override val createFromTitleOption: String = "शीर्षक बैंक से बनाएं"
    override val linkExistingTitleLabel: String = "शीर्षक बैंक आइटम जोड़ें"
    override val linkExistingNoteLabel: String = "रिसर्च नोट जोड़ें"
    override val linkExistingIdeaLabel: String = "आइडिया जोड़ें"
    override val noLinkedRecord: String = "कोई लिंक नहीं"
    override val linkedAssetsSummary: (Boolean, Boolean, Boolean) -> String = { hasT, hasN, hasI ->
        val parts = buildList {
            if (hasT) add("शीर्षक")
            if (hasN) add("नोट")
            if (hasI) add("आइडिया")
        }
        if (parts.isEmpty()) "कोई रिकॉर्ड लिंक नहीं" else "लिंक: ${parts.joinToString(", ")}"
    }
    override val fieldMainTitle: String = "मास्टर वीडियो शीर्षक"
    override val fieldAltTitles: String = "वैकल्पिक शीर्षक"
    override val fieldDescription: String = "विवरण (Description)"
    override val fieldHashtags: String = "हैशटैग्स"
    override val fieldSeoTags: String = "SEO टैग्स"
    override val fieldScript: String = "स्क्रिप्ट सारांश"
    override val fieldThumbnailConcept: String = "थंबनेल कॉन्सेप्ट"
    override val fieldMainTopic: String = "मुख्य विषय"
    override val fieldSubtopic: String = "उप-विषय (Subtopic)"
    override val fieldContentFormat: String = "कंटेंट फ़ॉर्मेट"
    override val fieldVideoType: String = "वीडियो प्रकार"
    override val fieldResearchNotes: String = "रिसर्च नोट्स"
    override val multiPlatformSectionTitle: String = "मल्टी-प्लेटफ़ॉर्म पब्लिशिंग रिकॉर्ड्स"
    override val multiPlatformIndependenceHint: String = "प्रत्येक प्लेटफ़ॉर्म का शीर्षक, तिथि, लिंक और आँकड़े पूरी तरह स्वतंत्र रहते हैं"
    override val noPlatformUploadsYet: String = "अभी कोई प्लेटफ़ॉर्म अपलोड नहीं जुड़ा"
    override val fieldPlatformTitle: String = "प्लेटफ़ॉर्म-विशिष्ट शीर्षक"
    override val fieldPlatformDescription: String = "प्लेटफ़ॉर्म विवरण"
    override val fieldPlatformThumbnail: String = "प्लेटफ़ॉर्म थंबनेल नोट"
    override val fieldVideoUrl: String = "वीडियो URL / लिंक"
    override val platformUploadsCountBadge: (Int) -> String = { "$it प्लेटफ़ॉर्म अपलोड" }

    // 4. Performance Tracker
    override val performanceEmptyTitle: String = "ट्रैक करने के लिए कोई प्लेटफ़ॉर्म अपलोड नहीं"
    override val performanceEmptySubtitle: String = "पहले वीडियो मैनेजर में कोई प्लेटफ़ॉर्म अपलोड जोड़ें, फिर मैनुअल व्यूज़ और स्नैपशॉट दर्ज करें"
    override val manualTrackingNotice: String = "मैनुअल परफॉर्मेंस एंट्री — डेटा सीधे आपके द्वारा दर्ज स्नैपशॉट से सुरक्षित रहता है"
    override val selectVideoFilter: String = "क्रॉस-प्लेटफ़ॉर्म तुलना के लिए वीडियो चुनें"
    override val metricCurrentViews: String = "वर्तमान व्यूज़"
    override val metricPreviousViews: String = "पिछले व्यूज़"
    override val metricViewsGained: String = "व्यूज़ वृद्धि"
    override val metricGrowthPct: String = "ग्रोथ %"
    override val metricShares: String = "शेयर"
    override val metricFollowersGained: String = "फ़ॉलोअर्स जुड़े"
    override val metricEngagementRate: String = "एंगेजमेंट रेट"
    override val snapshotHistoryTitle: String = "स्नैपशॉट इतिहास"
    override val snapshotHistoryEmpty: String = "अभी कोई स्नैपशॉट नहीं — 'परफॉर्मेंस अपडेट करें' दबाकर पहला रिकॉर्ड जोड़ें"
    override val performanceTrendChartTitle: String = "व्यूज़ प्रगति ट्रेंड"
    override val performanceTrendChartSubtitle: String = "तिथि के अनुसार मैनुअल स्नैपशॉट ग्रोथ"
    override val crossPlatformComparisonTitle: String = "समान वीडियो की क्रॉस-प्लेटफ़ॉर्म तुलना"
    override val crossPlatformComparisonSubtitle: String = "एक ही वीडियो के विभिन्न प्लेटफ़ॉर्म पर प्रदर्शन की तुलना"
    override val snapshotNotesLabel: String = "स्नैपशॉट नोट्स"

    // 5. Platform Intelligence & 9. Manual Trend Research
    override val platformSelectorLabel: String = "विश्लेषण के लिए प्लेटफ़ॉर्म चुनें"
    override val platformAvgViews: String = "औसत व्यूज़ / वीडियो"
    override val platformBestVideo: String = "सर्वश्रेष्ठ वीडियो"
    override val platformLowestVideo: String = "सबसे कम प्रदर्शन"
    override val platformWeeklyGrowth: String = "7-दिन स्नैपशॉट वृद्धि"
    override val platformMonthlyGrowth: String = "30-दिन स्नैपशॉट वृद्धि"
    override val platformTopTopicsTitle: String = "शीर्ष प्रदर्शन करने वाले विषय"
    override val platformCategoryCompareTitle: String = "श्रेणी के अनुसार प्रदर्शन तुलना"
    override val platformNoUploadsForSelected: String = "इस प्लेटफ़ॉर्म पर अभी कोई अपलोड रिकॉर्ड नहीं है"
    override val manualTrendsSectionTitle: String = "मैनुअल बाहरी ट्रेंड रिसर्च"
    override val manualTrendsSectionSubtitle: String = "आपके द्वारा शोधित प्लेटफ़ॉर्म ट्रेंड्स (आपके स्वयं के परफॉर्मेंस डेटा से अलग)"
    override val manualTrendsBadge: String = "मैनुअल रिसर्च"
    override val manualTrendsEmptyTitle: String = "कोई ट्रेंड रिसर्च सहेजी नहीं गई"
    override val manualTrendsEmptySubtitle: String = "बाहरी प्लेटफ़ॉर्म पर देखे गए ट्रेंडिंग विषयों को आइडिया और वीडियो प्लान में बदलने के लिए सहेजें"
    override val fieldTrendTopic: String = "ट्रेंड विषय का नाम"
    override val fieldResearchSource: String = "रिसर्च स्रोत (जैसे YouTube Explore, Soraivy)"
    override val fieldTrendDescription: String = "ट्रेंड विवरण"
    override val fieldPotentialAngle: String = "संभावित कंटेंट एंगल"
    override val convertTrendToIdea: String = "आइडिया बनाएं"
    override val convertTrendToVideo: String = "मास्टर वीडियो बनाएं"

    // 6. Smart Recommendations & 12. Conversion Workflow
    override val recommendationsSignalHeader: String = "आपके डेटा पर आधारित कंटेंट सिग्नल"
    override val insufficientDataTitle: String = "पर्याप्त परफॉर्मेंस डेटा अभी उपलब्ध नहीं है"
    override val insufficientDataDefaultReason: String = "स्मार्ट सुझाव प्राप्त करने के लिए कम से कम 2 मास्टर वीडियो, प्लेटफ़ॉर्म अपलोड और उनके वास्तविक व्यूज़/स्नैपशॉट दर्ज करें। हम नकली वायरल दावे नहीं बनाते।"
    override val insufficientDataNoViewsReason: String = "परफॉर्मेंस ट्रैकर में कम से कम एक अपलोड के व्यूज़ या स्नैपशॉट अपडेट करें ताकि इंजन मजबूत व कमजोर विषयों का विश्लेषण कर सके।"
    override val strongTopicsLabel: String = "मजबूत विषय"
    override val growingTopicsLabel: String = "तेज़ी से बढ़ते विषय"
    override val weakTopicsLabel: String = "सुधार योग्य विषय"
    override val bestFormatsLabel: String = "शीर्ष फ़ॉर्मेट"
    override val contentGapsLabel: String = "कंटेंट अवसर (Gaps)"
    override val recWhySuggested: String = "क्यों सुझाया गया"
    override val recInspiredBy: String = "प्रेरणा स्रोत वीडियो"
    override val recPositiveSignalPlatform: String = "सकारात्मक सिग्नल प्लेटफ़ॉर्म"
    override val recAlternativeAngle: String = "नया कंटेंट एंगल"
    override val recSuggestedFormat: String = "सुझाया गया फ़ॉर्मेट"
    override val convertToIdeaBtn: String = "आइडिया"
    override val convertToTitleBtn: String = "शीर्षक"
    override val convertToScriptBtn: String = "स्क्रिप्ट"
    override val convertToProjectBtn: String = "प्रोजेक्ट"
    override val convertToCalendarBtn: String = "शेड्यूल"

    // 7. Daily & Weekly Targets + 11. Pending & Missed Queues
    override val targetsSectionTitle: String = "दैनिक, साप्ताहिक और मासिक अपलोड लक्ष्य"
    override val targetsSectionSubtitle: String = "वैश्विक (सभी) तथा प्रत्येक प्लेटफ़ॉर्म के अलग लक्ष्य सेट करें"
    override val globalTargetLabel: String = "कुल सभी प्लेटफ़ॉर्म"
    override val targetTodayStatus: (Int, Int, Int) -> String = { comp, tgt, rem ->
        "आज: $comp / $tgt पूर्ण • शेष: $rem"
    }
    override val targetWeeklyStatus: (Int, Int) -> String = { comp, tgt ->
        "सप्ताह: $comp / $tgt"
    }
    override val targetMonthlyStatus: (Int, Int) -> String = { comp, tgt ->
        "माह: $comp / $tgt"
    }
    override val uniqueVsTotalTargetNote: (Int, Int) -> String = { uniqueToday, uploadsToday ->
        "आज: $uniqueToday अद्वितीय वीडियो ($uploadsToday प्लेटफ़ॉर्म अपलोड)"
    }
    override val manualConfirmRuleNote: String = "सुरक्षा नियम: बिना आपकी पुष्टि के कोई भी अपलोड स्वतः 'प्रकाशित' नहीं माना जाता।"
    override val queueSectionTitle: String = "लंबित, छूटे हुए और पाइपलाइन कतार"
    override val queueMissedVsCompleted: (Int, Int) -> String = { missed, comp ->
        "छूटे/ओवरड्यू: $missed • पूर्ण/प्रकाशित: $comp"
    }
    override val queueTodaysPending: String = "आज लंबित"
    override val queueUpcoming: String = "आगामी अपलोड"
    override val queueOverdue: String = "ओवरड्यू / छूटे हुए"
    override val queueInProduction: String = "प्रोडक्शन में"
    override val queueReadyToPublish: String = "प्रकाशन के लिए तैयार"
    override val queuePublished: String = "प्रकाशित"
    override val queueEmptyBucket: String = "इस कतार में अभी कोई आइटम नहीं है"

    override fun recAngleWhyStrong(topic: String, avgViews: Long): String =
        "\"$topic\" विषय पर आपके वीडियो औसतन $avgViews व्यूज़ के साथ उच्च प्रदर्शन कर रहे हैं।"

    override fun recAngleWhyGrowing(topic: String, growthPct: Float): String =
        "\"$topic\" पर हालिया स्नैपशॉट में +${String.format("%.1f", growthPct)}% की सकारात्मक वृद्धि दर्ज हुई है।"

    override fun recAngleWhyGap(topic: String, missingFormat: String): String =
        "आपने \"$topic\" पर अभी \"$missingFormat\" फ़ॉर्मेट आज़माया नहीं है — यह मौजूदा दर्शकों को नया मूल्य दे सकता है।"

    override fun recAngleTitle(topic: String, formatLabel: String): String =
        "$topic: $formatLabel"

    override fun recAngleDesc(formatLabel: String, platform: String): String =
        "$platform पर $formatLabel एंगल में गहराई और व्यावहारिक उदाहरण शामिल करें।"

    // Feedback Toasts
    override val fbMasterVideoSaved: String = "मास्टर वीडियो सहेजा गया"
    override val fbMasterVideoDeleted: String = "मास्टर वीडियो हटाया गया"
    override val fbMasterVideoCreatedFromIdea: String = "आइडिया से मास्टर वीडियो तैयार हुआ"
    override val fbMasterVideoCreatedFromTitle: String = "शीर्षक बैंक से मास्टर वीडियो तैयार हुआ"
    override val fbPublishRecordSaved: String = "प्लेटफ़ॉर्म पब्लिशिंग रिकॉर्ड सहेजा गया"
    override val fbPublishRecordDeleted: String = "प्लेटफ़ॉर्म रिकॉर्ड हटाया गया"
    override val fbMarkedPublished: String = "प्रकाशन कन्फर्म किया गया"
    override val fbSnapshotSaved: String = "परफॉर्मेंस स्नैपशॉट सहेजा गया"
    override val fbCalendarEventSaved: String = "कैलेंडर कार्य सहेजा गया"
    override val fbCalendarEventRescheduled: String = "कार्य की तिथि रीशेड्यूल की गई"
    override val fbCalendarEventDeleted: String = "कैलेंडर कार्य हटाया गया"
    override val fbTargetSaved: String = "अपलोड लक्ष्य अपडेट किया गया"
    override val fbTargetDeleted: String = "लक्ष्य हटाया गया"
    override val fbTrendSaved: String = "ट्रेंड रिसर्च सहेजी गई"
    override val fbTrendDeleted: String = "ट्रेंड रिसर्च हटाई गई"
    override val fbConvertedToIdea: String = "सुझाव को आइडिया बैंक में सहेजा गया"
    override val fbConvertedToTitle: String = "सुझाव को शीर्षक बैंक में सहेजा गया"
    override val fbConvertedToScript: String = "सुझाव से नई स्क्रिप्ट बनाई गई"
    override val fbConvertedToProject: String = "सुझाव को वीडियो प्रोजेक्ट में जोड़ा गया"
    override val fbConvertedToCalendar: String = "सुझाव को कंटेंट कैलेंडर में शेड्यूल किया गया"
    override val fbTrendConvertedToVideo: String = "ट्रेंड रिसर्च से मास्टर वीडियो बनाया गया"
}
