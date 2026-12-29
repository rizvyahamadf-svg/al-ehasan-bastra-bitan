package com.example.i18n

import androidx.compose.runtime.Immutable

enum class AppLanguage(val code: String) {
    BN("bn"),
    EN("en");

    fun toggle(): AppLanguage = if (this == BN) EN else BN

    companion object {
        fun fromCode(code: String?): AppLanguage = if (code == "en") EN else BN
    }
}

/**
 * Bilingual string contract implemented as an interface (rather than a data class)
 * so it has zero constructor parameters and never hits the JVM/DEX 255-parameter limit.
 */
@Immutable
interface AppStrings {
    val appName: String
    val appSubtitle: String
    val toggleLangLabel: String
    // Sync Status
    val statusOnlineSynced: String
    val statusOfflineSaved: String
    val statusLocalMode: String
    val statusSyncing: String
    // Lock Screen (no password hint!)
    val lockWelcomeTitle: String
    val lockSubtitle: String
    val yourNameLabel: String
    val yourNamePlaceholder: String
    val shopPasswordLabel: String
    val shopPasswordPlaceholder: String
    val showPassword: String
    val hidePassword: String
    val unlockButton: String
    val errorNameRequired: String
    val errorWrongPassword: String
    val lockAutoResetNotice: String
    // Bottom Nav
    val navToday: String
    val navExpenses: String
    val navStaff: String
    val navHistory: String
    val navSettings: String
    // Today / Dashboard
    val todaySheetLabel: String
    val totalSales: String
    val totalExpenses: String
    val cashInHand: String
    val sabekCashLabel: String
    val editSabekCashTitle: String
    val sabekCashHint: String
    val carryFromPrevDay: String
    val prevDayBalanceInfo: String
    val sabekCashSavedMsg: String
    val addSale: String
    val addExpense: String
    val khataPhotosTitle: String
    val khataPhotosSubtitle: String
    val takePhoto: String
    val chooseGallery: String
    val noPhotosToday: String
    val todayEntriesTitle: String
    val filterAll: String
    val filterSales: String
    val filterExpenses: String
    val noEntriesToday: String
    val noEntriesTodayTip: String
    val addedByPrefix: String
    val saleLabel: String
    val generalExpenseLabel: String
    val shaptaLabel: String
    val betonLabel: String
    val amountLabel: String
    val noteLabel: String
    val saleNoteHint: String
    val expenseNoteHint: String
    val saveButton: String
    val cancelButton: String
    val deleteButton: String
    val editButton: String
    val confirmDeleteTitle: String
    val confirmDeleteEntry: String
    val confirmDeleteStaff: String
    val confirmDeletePhoto: String
    val errorInvalidAmount: String
    // Add Sale Item & Quantity Selector
    val selectItemLabel: String
    val itemThreePiece: String
    val itemLungi: String
    val itemChador: String
    val itemGojKapor: String
    val itemOther: String
    val selectQuantityLabel: String
    val pcsUnit: String
    val gojUnit: String
    val customChipLabel: String
    val customPiecesLabel: String
    val gojInputLabel: String
    val noteOptionalLabel: String
    val saleExtraNoteHint: String
    val errorInvalidPieces: String
    val errorInvalidGoj: String
    val saveAndNextButton: String
    val saveAndNextExpenseButton: String
    val savedInlineBadge: String
    val saleDateLabel: String
    val expenseDateLabel: String
    val editSaleTitle: String
    val editExpenseTitle: String
    val updateButton: String
    val entryUpdatedMsg: String
    val backToToday: String
    val selectedDaySheetLabel: String
    val partyCategoryLabel: String
    val somitiCategoryLabel: String
    val catElectricity: String
    val catTeaSnacks: String
    val catTransport: String
    val catCarryBags: String
    val selectCategoryLabel: String
    val selectPartyLabel: String
    val addPartyButton: String
    val newPartyNameHint: String
    val noPartiesSavedHint: String
    val partySavedMsg: String
    val partyDeletedMsg: String
    val confirmDeleteParty: String
    val expenseExtraNoteHint: String
    val dailySoldSummaryTitle: String
    val shortThreePiece: String
    val shortLungi: String
    val shortChador: String
    val shortGoj: String
    val historySearchHint: String
    val allPartiesFilter: String
    val filterParty: String
    val filterSomiti: String
    val scopeThisMonth: String
    val scopeAllTime: String
    val filteredTotalLabel: String
    val noFilterMatches: String
    val todayStaffPayoutsTitle: String
    val noStaffPayoutsToday: String
    // Photo viewer
    val photoViewerTitle: String
    val closeLabel: String
    val shareLabel: String
    val zoomTip: String
    val photoSavedMsg: String
    val photoUploadingCloud: String
    val photoErrorMsg: String
    // Expenses Tab
    val expensesTabTitle: String
    val tabGeneralExpense: String
    val tabStaffPayout: String
    val selectStaffLabel: String
    val noStaffYetWarning: String
    val payoutTypeLabel: String
    val shaptaFull: String
    val betonFull: String
    val staffBalancePreview: String
    val quickNotesGeneral: List<String>
    val recordExpenseButton: String
    val recordPayoutButton: String
    val todayExpenseListTitle: String
    val noExpensesToday: String
    val expenseSavedMsg: String
    val saleSavedMsg: String
    val payoutSavedMsg: String
    val autoDeductHint: String
    // Staff Tab
    val staffTabTitle: String
    val addStaffButton: String
    val editStaffTitle: String
    val addStaffTitle: String
    val staffNameLabel: String
    val staffPhoneLabel: String
    val staffRoleLabel: String
    val monthlySalaryLabel: String
    val totalPayrollLabel: String
    val totalTakenLabel: String
    val totalRemainingLabel: String
    val takenSoFarLabel: String
    val remainingPayableLabel: String
    val overdrawnBadge: String
    val settledBadge: String
    val noStaffTitle: String
    val noStaffSubtitle: String
    val staffLedgerTitle: String
    val giveShaptaBeton: String
    val noPayoutsThisMonth: String
    val staffSavedMsg: String
    val errorStaffNameSalary: String
    val tapToViewLedger: String
    // History Tab
    val historyTabTitle: String
    val monthlySummaryTitle: String
    val monthlySales: String
    val monthlyExpenses: String
    val monthlyNetCash: String
    val pickDateButton: String
    val entriesCountSuffix: String
    val photosCountSuffix: String
    val noHistoryTitle: String
    val noHistorySubtitle: String
    val dailyBreakdownTitle: String
    val attachPhotoButton: String
    val noDataForSelectedDate: String
    // Settings Tab
    val settingsTabTitle: String
    val profileSectionTitle: String
    val saveNameButton: String
    val nameUpdatedMsg: String
    val languageSectionTitle: String
    val securitySectionTitle: String
    val currentPasswordLabel: String
    val newPasswordLabel: String
    val confirmNewPasswordLabel: String
    val changePasswordButton: String
    val passwordChangedMsg: String
    val errorCurrentPasswordWrong: String
    val errorPasswordTooShort: String
    val errorPasswordMismatch: String
    val cloudSyncTitle: String
    val cloudSyncSubtitle: String
    val firebaseConfigLabel: String
    val firebaseConfigHint: String
    val connectCloudButton: String
    val syncNowButton: String
    val disconnectCloudButton: String
    val cloudConnectedMsg: String
    val cloudDisconnectedMsg: String
    val cloudInvalidConfigMsg: String
    val syncSuccessMsg: String
    val syncFailedMsg: String
    val lastSyncedPrefix: String
    val neverSynced: String
    val cloudinarySectionTitle: String
    val cloudinaryCloudNameLabel: String
    val cloudinaryPresetLabel: String
    val saveCloudinaryButton: String
    val cloudinarySavedMsg: String
    val cloudinaryHint: String
    val backupSectionTitle: String
    val exportBackupButton: String
    val importBackupButton: String
    val exportSuccessMsg: String
    val importSuccessMsg: String
    val importFailedMsg: String
    val lockAppButton: String
    val lockAppSubtitle: String
    val entriesUnit: String
    // Multi-Item Sale, Return & Exchange
    val addAnotherItem: String
    val addToListButton: String
    val totalAmountLabel: String
    val selectedItemsLabel: String
    val itemAddedHint: String
    val returnLabel: String
    val returnBadge: String
    val refundAmountLabel: String
    val returnSavedMsg: String
    val editReturnTitle: String
    val filterReturns: String
    val saveAndNextReturnButton: String
    val exchangeLabel: String
    val exchangeBadge: String
    val returnedItemSection: String
    val newGivenItemSection: String
    val priceDiffLabel: String
    val diffCustomerPaid: String
    val diffRefunded: String
    val diffEven: String
    val exchangeSavedMsg: String
    val editExchangeTitle: String
    val filterExchanges: String
    val saveAndNextExchangeButton: String
    val errorAddItemRequired: String
    // Multi-Device User Profiles & Logged-in Devices
    val devicesSectionTitle: String
    val myProfileTitle: String
    val thisDeviceBadge: String
    val allDevicesTitle: String
    val changePhotoButton: String
    val chooseFromGallery: String
    val takeProfilePhoto: String
    val editDeviceTitle: String
    val deviceLabelInput: String
    val removeDeviceButton: String
    val confirmRemoveDevice: String
    val deviceUpdatedMsg: String
    val profilePhotoUpdatedMsg: String
    val deviceRemovedMsg: String
    val noOtherDevices: String
    val deviceOnline: String
    val removePhotoButton: String
}

object BengaliStrings : AppStrings {
    override val appName = "আল-এহসান বস্ত্র বিতান"
    override val appSubtitle = "দৈনিক হিসাব ও স্টাফ ব্যবস্থাপনা"
    override val toggleLangLabel = "EN"
    override val statusOnlineSynced = "অনলাইন সিঙ্কড"
    override val statusOfflineSaved = "অফলাইনে সংরক্ষিত"
    override val statusLocalMode = "লোকাল মোড"
    override val statusSyncing = "সিঙ্ক হচ্ছে..."
    override val lockWelcomeTitle = "দোকান আনলক করুন"
    override val lockSubtitle = "আপনার নাম ও দোকানের পাসওয়ার্ড দিয়ে প্রবেশ করুন"
    override val yourNameLabel = "আপনার নাম"
    override val yourNamePlaceholder = "যেমন: মালিক, ম্যানেজার বা স্টাফ"
    override val shopPasswordLabel = "দোকানের পাসওয়ার্ড"
    override val shopPasswordPlaceholder = "পাসওয়ার্ড লিখুন"
    override val showPassword = "পাসওয়ার্ড দেখুন"
    override val hidePassword = "পাসওয়ার্ড লুকান"
    override val unlockButton = "প্রবেশ করুন"
    override val errorNameRequired = "অনুগ্রহ করে আপনার নাম লিখুন"
    override val errorWrongPassword = "পাসওয়ার্ড সঠিক নয়, আবার চেষ্টা করুন"
    override val lockAutoResetNotice = "অন্য ডিভাইস থেকে দোকানের পাসওয়ার্ড পরিবর্তন করা হয়েছে। নতুন পাসওয়ার্ড দিন।"
    override val navToday = "আজকের হিসাব"
    override val navExpenses = "খরচ"
    override val navStaff = "স্টাফ"
    override val navHistory = "আগের হিসাব"
    override val navSettings = "সেটিংস"
    override val todaySheetLabel = "আজকের খাতা"
    override val totalSales = "আজকের বিক্রি"
    override val totalExpenses = "আজকের খরচ"
    override val cashInHand = "হাতে নগদ"
    override val sabekCashLabel = "সাবেক ক্যাশ"
    override val editSabekCashTitle = "সাবেক ক্যাশ লিখুন"
    override val sabekCashHint = "আগের দিনের জের বা শুরুর ক্যাশ (যেমন: ৫০০)"
    override val carryFromPrevDay = "আগের দিনের জের আনুন"
    override val prevDayBalanceInfo = "আগের দিনের সমাপনী জের"
    override val sabekCashSavedMsg = "সাবেক ক্যাশ সংরক্ষণ করা হয়েছে"
    override val addSale = "+ বিক্রি যোগ করুন"
    override val addExpense = "+ খরচ যোগ করুন"
    override val khataPhotosTitle = "দৈনিক হিসাব খাতার ছবি"
    override val khataPhotosSubtitle = "হাতে লেখা খাতার পাতা সংরক্ষণ করুন"
    override val takePhoto = "ক্যামেরা"
    override val chooseGallery = "গ্যালারি"
    override val noPhotosToday = "আজকের খাতার কোনো ছবি যোগ করা হয়নি"
    override val todayEntriesTitle = "আজকের লেনদেন"
    override val filterAll = "সব"
    override val filterSales = "বিক্রি"
    override val filterExpenses = "খরচ"
    override val noEntriesToday = "আজ এখনো কোনো হিসাব যোগ হয়নি"
    override val noEntriesTodayTip = "শুরু করতে উপরের \"বিক্রি যোগ করুন\" বা \"খরচ যোগ করুন\" বাটনে ট্যাপ করুন।"
    override val addedByPrefix = "লিখেছেন:"
    override val saleLabel = "বিক্রি"
    override val generalExpenseLabel = "সাধারণ খরচ"
    override val shaptaLabel = "সাপ্তা"
    override val betonLabel = "বেতন"
    override val amountLabel = "টাকার পরিমাণ (৳)"
    override val noteLabel = "বিবরণ / নোট"
    override val saleNoteHint = "যেমন: শাড়ি, থ্রি-পিস, লুঙ্গি বিক্রি"
    override val expenseNoteHint = "যেমন: বিদ্যুৎ বিল, চা-নাস্তা, ভাড়া"
    override val saveButton = "সংরক্ষণ করুন"
    override val cancelButton = "বাতিল"
    override val deleteButton = "মুছে ফেলুন"
    override val editButton = "সম্পাদনা"
    override val confirmDeleteTitle = "নিশ্চিত করুন"
    override val confirmDeleteEntry = "আপনি কি এই লেনদেনটি মুছে ফেলতে চান?"
    override val confirmDeleteStaff = "এই স্টাফকে তালিকা থেকে মুছে ফেলতে চান? আগের খরচের হিসাব অক্ষুণ্ণ থাকবে।"
    override val confirmDeletePhoto = "খাতার এই ছবিটি মুছে ফেলতে চান?"
    override val errorInvalidAmount = "সঠিক টাকার পরিমাণ লিখুন"
    override val selectItemLabel = "পণ্য নির্বাচন করুন"
    override val itemThreePiece = "থ্রি-পিস ড্রেস"
    override val itemLungi = "লুঙ্গি"
    override val itemChador = "চাদর"
    override val itemGojKapor = "গজ কাপড়"
    override val itemOther = "অন্যান্য"
    override val selectQuantityLabel = "পরিমাণ নির্বাচন করুন"
    override val pcsUnit = "পিস"
    override val gojUnit = "গজ"
    override val customChipLabel = "কাস্টম"
    override val customPiecesLabel = "কত পিস?"
    override val gojInputLabel = "কত গজ? (যেমন: 1.5, 2.5)"
    override val noteOptionalLabel = "বিবরণ / নোট (ঐচ্ছিক)"
    override val saleExtraNoteHint = "অতিরিক্ত কোনো তথ্য (রঙ, ক্রেতা ইত্যাদি)"
    override val errorInvalidPieces = "সঠিক পিস সংখ্যা লিখুন"
    override val errorInvalidGoj = "সঠিক গজের পরিমাণ লিখুন (যেমন: 1.5)"
    override val saveAndNextButton = "সেভ + পরের বিক্রি"
    override val saveAndNextExpenseButton = "সেভ + পরের খরচ"
    override val savedInlineBadge = "✓ সংরক্ষিত"
    override val saleDateLabel = "বিক্রির তারিখ"
    override val expenseDateLabel = "খরচের তারিখ"
    override val editSaleTitle = "বিক্রি এডিট করুন"
    override val editExpenseTitle = "খরচ এডিট করুন"
    override val updateButton = "আপডেট করুন"
    override val entryUpdatedMsg = "লেনদেন আপডেট করা হয়েছে"
    override val backToToday = "আজকে ফিরুন"
    override val selectedDaySheetLabel = "নির্বাচিত দিনের খাতা"
    override val partyCategoryLabel = "পার্টি"
    override val somitiCategoryLabel = "সমিতি"
    override val catElectricity = "বিদ্যুৎ বিল"
    override val catTeaSnacks = "চা-নাস্তা"
    override val catTransport = "যাতায়াত / ভাড়া"
    override val catCarryBags = "পলিথিন / ব্যাগ"
    override val selectCategoryLabel = "খরচের ধরন নির্বাচন করুন"
    override val selectPartyLabel = "পার্টির নাম নির্বাচন করুন"
    override val addPartyButton = "+ নতুন পার্টি"
    override val newPartyNameHint = "যেমন: রহমান টেক্সটাইল, মদিনা বস্ত্রালয়"
    override val noPartiesSavedHint = "এখনো কোনো পার্টির নাম সেভ করা নেই — \"+ নতুন পার্টি\" ট্যাপ করুন"
    override val partySavedMsg = "পার্টির নাম সংরক্ষিত হয়েছে"
    override val partyDeletedMsg = "পার্টির নাম মুছে ফেলা হয়েছে"
    override val confirmDeleteParty = "এই সেভ করা পার্টির নামটি তালিকা থেকে মুছে ফেলতে চান?"
    override val expenseExtraNoteHint = "অতিরিক্ত কোনো বিবরণ বা নোট"
    override val dailySoldSummaryTitle = "দৈনিক বিক্রির সামারি"
    override val shortThreePiece = "থ্রি-পিস"
    override val shortLungi = "লুঙ্গি"
    override val shortChador = "চাদর"
    override val shortGoj = "গজ কাপড়"
    override val historySearchHint = "পার্টি, আইটেম বা নোট খুঁজুন..."
    override val allPartiesFilter = "সব পার্টি"
    override val filterParty = "পার্টি"
    override val filterSomiti = "সমিতি"
    override val scopeThisMonth = "এই মাস"
    override val scopeAllTime = "সব মাস"
    override val filteredTotalLabel = "ফিল্টার মোট"
    override val noFilterMatches = "এই ফিল্টারের সাথে মিলছে এমন কোনো লেনদেন পাওয়া যায়নি"
    override val todayStaffPayoutsTitle = "আজকের স্টাফ পেমেন্ট (আলাদা খাতা)"
    override val noStaffPayoutsToday = "আজ কোনো স্টাফকে সাপ্তা বা বেতন দেওয়া হয়নি"
    override val photoViewerTitle = "হিসাব খাতার ছবি"
    override val closeLabel = "বন্ধ করুন"
    override val shareLabel = "শেয়ার"
    override val zoomTip = "জুম করতে দুই আঙুলে পিঞ্চ বা ডাবল-ট্যাপ করুন"
    override val photoSavedMsg = "খাতার ছবি সংরক্ষণ করা হয়েছে"
    override val photoUploadingCloud = "ক্লাউডে আপলোড হচ্ছে..."
    override val photoErrorMsg = "ছবি সংরক্ষণ করা যায়নি"
    override val expensesTabTitle = "খরচ ও স্টাফ পেমেন্ট"
    override val tabGeneralExpense = "সাধারণ খরচ"
    override val tabStaffPayout = "স্টাফ খরচ"
    override val selectStaffLabel = "স্টাফ নির্বাচন করুন"
    override val noStaffYetWarning = "প্রথমে স্টাফ ট্যাব থেকে অন্তত একজন স্টাফ যোগ করুন।"
    override val payoutTypeLabel = "পেমেন্টের ধরন"
    override val shaptaFull = "সাপ্তা (সাপ্তাহিক অগ্রিম)"
    override val betonFull = "বেতন (মাসিক বেতন)"
    override val staffBalancePreview = "চলতি মাসের বাকি পাওনা:"
    override val quickNotesGeneral = listOf("বিদ্যুৎ বিল", "চা-নাস্তা", "যাতায়াত / ভাড়া", "পার্টি", "সমিতি", "পলিথিন / ব্যাগ")
    override val recordExpenseButton = "খরচ সংরক্ষণ করুন"
    override val recordPayoutButton = "স্টাফ পেমেন্ট সংরক্ষণ করুন"
    override val todayExpenseListTitle = "আজকের খরচের তালিকা"
    override val noExpensesToday = "আজ এখনো কোনো খরচ লেখা হয়নি"
    override val expenseSavedMsg = "খরচ সংরক্ষণ করা হয়েছে"
    override val saleSavedMsg = "বিক্রি সংরক্ষণ করা হয়েছে"
    override val payoutSavedMsg = "স্টাফ পেমেন্ট স্টাফ খাতায় সংরক্ষিত হয়েছে"
    override val autoDeductHint = "স্টাফের বেতন ও সাপ্তা শুধু স্টাফ খাতায় সংরক্ষিত থাকবে — এটি আজকের বিক্রি, খরচ বা হাতে নগদ থেকে কাটা হবে না।"
    override val staffTabTitle = "স্টাফ ও বেতন ব্যবস্থাপনা"
    override val addStaffButton = "নতুন স্টাফ"
    override val editStaffTitle = "স্টাফের তথ্য সম্পাদনা"
    override val addStaffTitle = "নতুন স্টাফ যোগ করুন"
    override val staffNameLabel = "স্টাফের নাম"
    override val staffPhoneLabel = "মোবাইল নম্বর"
    override val staffRoleLabel = "পদবি / কাজ"
    override val monthlySalaryLabel = "মাসিক বেতন (৳)"
    override val totalPayrollLabel = "মোট বেতন"
    override val totalTakenLabel = "মোট নেওয়া"
    override val totalRemainingLabel = "মোট বাকি"
    override val takenSoFarLabel = "সাপ্তা / অগ্রিম নেওয়া"
    override val remainingPayableLabel = "বাকি পাওনা"
    override val overdrawnBadge = "অতিরিক্ত নেওয়া"
    override val settledBadge = "পরিশোধিত"
    override val noStaffTitle = "কোনো স্টাফ যোগ করা হয়নি"
    override val noStaffSubtitle = "স্টাফদের সাপ্তা ও বেতন হিসাব করতে \"নতুন স্টাফ\" বাটনে ট্যাপ করুন।"
    override val staffLedgerTitle = "মাসিক সাপ্তা ও বেতনের খাতা"
    override val giveShaptaBeton = "+ সাপ্তা / বেতন দিন"
    override val noPayoutsThisMonth = "এই মাসে এখনো কোনো সাপ্তা বা বেতন নেওয়া হয়নি।"
    override val staffSavedMsg = "স্টাফের তথ্য সংরক্ষণ করা হয়েছে"
    override val errorStaffNameSalary = "নাম ও সঠিক মাসিক বেতন লিখুন"
    override val tapToViewLedger = "বিস্তারিত খাতা দেখতে ট্যাপ করুন"
    override val historyTabTitle = "আগের হিসাব (আর্কাইভ)"
    override val monthlySummaryTitle = "মাসিক সারসংক্ষেপ"
    override val monthlySales = "মোট বিক্রি"
    override val monthlyExpenses = "মোট খরচ"
    override val monthlyNetCash = "নিট নগদ"
    override val pickDateButton = "তারিখ খুঁজুন"
    override val entriesCountSuffix = "টি এন্ট্রি"
    override val photosCountSuffix = "টি ছবি"
    override val noHistoryTitle = "এই মাসে কোনো হিসাব নেই"
    override val noHistorySubtitle = "অন্য মাস বেছে নিন অথবা আজকের হিসাব যোগ করুন।"
    override val dailyBreakdownTitle = "দৈনিক বিস্তারিত হিসাব"
    override val attachPhotoButton = "ছবি যোগ করুন"
    override val noDataForSelectedDate = "এই তারিখে কোনো লেনদেন বা ছবি পাওয়া যায়নি।"
    override val settingsTabTitle = "সেটিংস"
    override val profileSectionTitle = "আপনার প্রোফাইল"
    override val saveNameButton = "নাম আপডেট করুন"
    override val nameUpdatedMsg = "আপনার নাম আপডেট হয়েছে"
    override val languageSectionTitle = "ভাষা নির্বাচন (Language)"
    override val securitySectionTitle = "দোকানের নিরাপত্তা পাসওয়ার্ড"
    override val currentPasswordLabel = "বর্তমান পাসওয়ার্ড"
    override val newPasswordLabel = "নতুন পাসওয়ার্ড"
    override val confirmNewPasswordLabel = "নতুন পাসওয়ার্ড নিশ্চিত করুন"
    override val changePasswordButton = "পাসওয়ার্ড পরিবর্তন করুন"
    override val passwordChangedMsg = "পাসওয়ার্ড সফলভাবে পরিবর্তন হয়েছে"
    override val errorCurrentPasswordWrong = "বর্তমান পাসওয়ার্ড সঠিক নয়"
    override val errorPasswordTooShort = "পাসওয়ার্ড কমপক্ষে ৪ অক্ষরের হতে হবে"
    override val errorPasswordMismatch = "নতুন পাসওয়ার্ড দুটি মেলেনি"
    override val cloudSyncTitle = "ক্লাউড সিঙ্ক (Firebase Config)"
    override val cloudSyncSubtitle = "বিল্ট-ইন Firebase ক্লাউড সিঙ্ক স্বয়ংক্রিয়ভাবে চালু আছে। প্রয়োজন হলে অন্য Firebase Web Config JSON পেস্ট করে পরিবর্তন করতে পারেন।"
    override val firebaseConfigLabel = "Firebase Web Config JSON"
    override val firebaseConfigHint = """{"apiKey":"...","projectId":"...","authDomain":"..."}"""
    override val connectCloudButton = "সংযুক্ত করুন ও সিঙ্ক করুন"
    override val syncNowButton = "এখনই সিঙ্ক করুন"
    override val disconnectCloudButton = "সংযোগ বিচ্ছিন্ন করুন"
    override val cloudConnectedMsg = "ক্লাউড সিঙ্ক চালু হয়েছে"
    override val cloudDisconnectedMsg = "ক্লাউড সংযোগ বিচ্ছিন্ন করা হয়েছে (লোকাল মোড)"
    override val cloudInvalidConfigMsg = "সঠিক Firebase Config JSON দিন (apiKey ও projectId প্রয়োজন)"
    override val syncSuccessMsg = "ক্লাউডের সাথে সফলভাবে সিঙ্ক হয়েছে"
    override val syncFailedMsg = "সিঙ্ক করা যায়নি — ইন্টারনেট বা Firebase rules পরীক্ষা করুন"
    override val lastSyncedPrefix = "সর্বশেষ সিঙ্ক:"
    override val neverSynced = "এখনো সিঙ্ক হয়নি"
    override val cloudinarySectionTitle = "Cloudinary ছবি আপলোড (ঐচ্ছিক)"
    override val cloudinaryCloudNameLabel = "Cloud Name"
    override val cloudinaryPresetLabel = "Unsigned Upload Preset"
    override val saveCloudinaryButton = "Cloudinary সেভ করুন"
    override val cloudinarySavedMsg = "Cloudinary সেটিংস সংরক্ষিত হয়েছে"
    override val cloudinaryHint = "খাতার ছবি Firestore-এর বদলে Cloudinary-তে রাখতে এটি সেট করুন।"
    override val backupSectionTitle = "ডেটা ব্যাকআপ ও পুনরুদ্ধার"
    override val exportBackupButton = "ব্যাকআপ এক্সপোর্ট (JSON)"
    override val importBackupButton = "ব্যাকআপ ইম্পোর্ট"
    override val exportSuccessMsg = "ব্যাকআপ ফাইল প্রস্তুত হয়েছে"
    override val importSuccessMsg = "ব্যাকআপ সফলভাবে পুনরুদ্ধার হয়েছে"
    override val importFailedMsg = "ব্যাকআপ ফাইল পড়া যায়নি"
    override val lockAppButton = "অ্যাপ লক করুন"
    override val lockAppSubtitle = "পুনরায় পাসওয়ার্ড দিয়ে প্রবেশ করতে হবে"
    override val entriesUnit = "টি"
    // Multi-Item Sale, Return & Exchange
    override val addAnotherItem = "+ আরেকটি আইটেম"
    override val addToListButton = "তালিকায় যোগ করুন"
    override val totalAmountLabel = "মোট টাকার পরিমাণ (৳)"
    override val selectedItemsLabel = "নির্বাচিত আইটেম"
    override val itemAddedHint = "আইটেম তালিকায় যোগ হয়েছে"
    override val returnLabel = "ফেরত"
    override val returnBadge = "ফেরত"
    override val refundAmountLabel = "ফেরত দেওয়া টাকা (৳)"
    override val returnSavedMsg = "মাল ফেরত সংরক্ষণ করা হয়েছে"
    override val editReturnTitle = "ফেরত এডিট করুন"
    override val filterReturns = "ফেরত"
    override val saveAndNextReturnButton = "সেভ + পরের ফেরত"
    override val exchangeLabel = "পাল্টানো"
    override val exchangeBadge = "পাল্টানো"
    override val returnedItemSection = "ফেরত নেওয়া আইটেম"
    override val newGivenItemSection = "নতুন দেওয়া আইটেম"
    override val priceDiffLabel = "টাকার পার্থক্য"
    override val diffCustomerPaid = "কাস্টমার দিল (+৳)"
    override val diffRefunded = "ফেরত দিলাম (-৳)"
    override val diffEven = "সমান (৳০)"
    override val exchangeSavedMsg = "মাল পাল্টানো সংরক্ষণ করা হয়েছে"
    override val editExchangeTitle = "পাল্টানো এডিট করুন"
    override val filterExchanges = "পাল্টানো"
    override val saveAndNextExchangeButton = "সেভ + পরের পাল্টানো"
    override val errorAddItemRequired = "অন্তত একটি আইটেম যোগ করুন"
    // Multi-Device User Profiles & Logged-in Devices
    override val devicesSectionTitle = "ইউজার প্রোফাইল ও লগইন করা ডিভাইস"
    override val myProfileTitle = "আমার প্রোফাইল"
    override val thisDeviceBadge = "এই ডিভাইস"
    override val allDevicesTitle = "লগইন করা সব ডিভাইস"
    override val changePhotoButton = "ছবি পরিবর্তন"
    override val chooseFromGallery = "গ্যালারি থেকে নিন"
    override val takeProfilePhoto = "ক্যামেরা দিয়ে তুলুন"
    override val editDeviceTitle = "ডিভাইস প্রোফাইল সম্পাদনা"
    override val deviceLabelInput = "ইউজার / ডিভাইসের নাম"
    override val removeDeviceButton = "ডিভাইস সরান"
    override val confirmRemoveDevice = "এই ডিভাইসটি তালিকা থেকে মুছে ফেলতে চান?"
    override val deviceUpdatedMsg = "ডিভাইস তথ্য আপডেট হয়েছে"
    override val profilePhotoUpdatedMsg = "প্রোফাইল ছবি আপডেট হয়েছে"
    override val deviceRemovedMsg = "ডিভাইসটি তালিকা থেকে সরানো হয়েছে"
    override val noOtherDevices = "এখনো অন্য কোনো ডিভাইস যুক্ত হয়নি"
    override val deviceOnline = "অনলাইন"
    override val removePhotoButton = "ছবি সরান"
}

object EnglishStrings : AppStrings {
    override val appName = "Al-Ehasan Bastra Bitan"
    override val appSubtitle = "Daily Accounting & Staff Manager"
    override val toggleLangLabel = "বাং"
    override val statusOnlineSynced = "Online Synced"
    override val statusOfflineSaved = "Offline Saved"
    override val statusLocalMode = "Local Mode"
    override val statusSyncing = "Syncing..."
    override val lockWelcomeTitle = "Unlock Shop Ledger"
    override val lockSubtitle = "Enter your name and shop password to continue"
    override val yourNameLabel = "Your Name"
    override val yourNamePlaceholder = "e.g., Owner, Manager, or Staff"
    override val shopPasswordLabel = "Shop Password"
    override val shopPasswordPlaceholder = "Enter password"
    override val showPassword = "Show password"
    override val hidePassword = "Hide password"
    override val unlockButton = "Unlock App"
    override val errorNameRequired = "Please enter your name"
    override val errorWrongPassword = "Incorrect password, please try again"
    override val lockAutoResetNotice = "The shop password was updated from another device. Please enter the new password."
    override val navToday = "Today"
    override val navExpenses = "Expenses"
    override val navStaff = "Staff"
    override val navHistory = "History"
    override val navSettings = "Settings"
    override val todaySheetLabel = "Today's Sheet"
    override val totalSales = "Today's Sales"
    override val totalExpenses = "Today's Expenses"
    override val cashInHand = "Cash in Hand"
    override val sabekCashLabel = "Sabek Cash"
    override val editSabekCashTitle = "Edit Sabek Cash"
    override val sabekCashHint = "Previous/opening cash balance (e.g., 500)"
    override val carryFromPrevDay = "Carry from Previous Day"
    override val prevDayBalanceInfo = "Previous day closing balance"
    override val sabekCashSavedMsg = "Sabek Cash updated"
    override val addSale = "+ Add Sale"
    override val addExpense = "+ Add Expense"
    override val khataPhotosTitle = "Daily Khata Photos"
    override val khataPhotosSubtitle = "Capture handwritten daily account pages"
    override val takePhoto = "Camera"
    override val chooseGallery = "Gallery"
    override val noPhotosToday = "No khata photos attached for today yet"
    override val todayEntriesTitle = "Today's Entries"
    override val filterAll = "All"
    override val filterSales = "Sales"
    override val filterExpenses = "Expenses"
    override val noEntriesToday = "No entries recorded today"
    override val noEntriesTodayTip = "Tap \"+ Add Sale\" or \"+ Add Expense\" above to start today's sheet."
    override val addedByPrefix = "By:"
    override val saleLabel = "Sale"
    override val generalExpenseLabel = "General Expense"
    override val shaptaLabel = "Shapta"
    override val betonLabel = "Beton"
    override val amountLabel = "Amount (৳)"
    override val noteLabel = "Note / Description"
    override val saleNoteHint = "e.g., Saree, Three-piece, Lungi sale"
    override val expenseNoteHint = "e.g., Electricity bill, Tea/Snacks, Transport"
    override val saveButton = "Save"
    override val cancelButton = "Cancel"
    override val deleteButton = "Delete"
    override val editButton = "Edit"
    override val confirmDeleteTitle = "Confirm Delete"
    override val confirmDeleteEntry = "Are you sure you want to delete this entry?"
    override val confirmDeleteStaff = "Remove this staff member? Previous expense entries will remain intact."
    override val confirmDeletePhoto = "Delete this khata photo?"
    override val errorInvalidAmount = "Please enter a valid amount"
    override val selectItemLabel = "Select Item"
    override val itemThreePiece = "3 Piece Dress"
    override val itemLungi = "Lungi"
    override val itemChador = "Chador"
    override val itemGojKapor = "Goj Kapor"
    override val itemOther = "Other"
    override val selectQuantityLabel = "Select Quantity"
    override val pcsUnit = "pcs"
    override val gojUnit = "Goj"
    override val customChipLabel = "Custom"
    override val customPiecesLabel = "Enter pieces"
    override val gojInputLabel = "How many Goj? (e.g., 1.5, 2.5)"
    override val noteOptionalLabel = "Note (Optional)"
    override val saleExtraNoteHint = "Extra detail (color, customer, etc.)"
    override val errorInvalidPieces = "Please enter a valid piece count"
    override val errorInvalidGoj = "Please enter a valid Goj measurement (e.g., 1.5)"
    override val saveAndNextButton = "Save & Next"
    override val saveAndNextExpenseButton = "Save & Next"
    override val savedInlineBadge = "✓ Saved"
    override val saleDateLabel = "Sale Date"
    override val expenseDateLabel = "Expense Date"
    override val editSaleTitle = "Edit Sale"
    override val editExpenseTitle = "Edit Expense"
    override val updateButton = "Update"
    override val entryUpdatedMsg = "Entry updated"
    override val backToToday = "Back to Today"
    override val selectedDaySheetLabel = "Selected Date"
    override val partyCategoryLabel = "Party"
    override val somitiCategoryLabel = "Somiti"
    override val catElectricity = "Electricity"
    override val catTeaSnacks = "Tea & Snacks"
    override val catTransport = "Transport"
    override val catCarryBags = "Carry Bags"
    override val selectCategoryLabel = "Select Category"
    override val selectPartyLabel = "Select Party Name"
    override val addPartyButton = "+ Add Party"
    override val newPartyNameHint = "e.g., Rahman Textile, Madina Bostraloy"
    override val noPartiesSavedHint = "No party names saved yet — tap \"+ Add Party\""
    override val partySavedMsg = "Party name saved"
    override val partyDeletedMsg = "Party name removed"
    override val confirmDeleteParty = "Remove this saved party name from the list?"
    override val expenseExtraNoteHint = "Extra detail or note"
    override val dailySoldSummaryTitle = "Daily Sold Summary"
    override val shortThreePiece = "3 Piece"
    override val shortLungi = "Lungi"
    override val shortChador = "Chador"
    override val shortGoj = "Goj"
    override val historySearchHint = "Search party, item, or note..."
    override val allPartiesFilter = "All Parties"
    override val filterParty = "Party"
    override val filterSomiti = "Somiti"
    override val scopeThisMonth = "This Month"
    override val scopeAllTime = "All Time"
    override val filteredTotalLabel = "Filtered Total"
    override val noFilterMatches = "No matching entries found for this filter"
    override val todayStaffPayoutsTitle = "Today's Staff Payouts (Separate)"
    override val noStaffPayoutsToday = "No staff salary or shapta recorded today"
    override val photoViewerTitle = "Khata Photo"
    override val closeLabel = "Close"
    override val shareLabel = "Share"
    override val zoomTip = "Pinch or double-tap to zoom"
    override val photoSavedMsg = "Khata photo saved"
    override val photoUploadingCloud = "Uploading to cloud..."
    override val photoErrorMsg = "Could not save photo"
    override val expensesTabTitle = "Expenses & Staff Payouts"
    override val tabGeneralExpense = "General Expense"
    override val tabStaffPayout = "Staff Payout"
    override val selectStaffLabel = "Select Staff Member"
    override val noStaffYetWarning = "Add at least one staff member in the Staff tab first."
    override val payoutTypeLabel = "Payout Type"
    override val shaptaFull = "Shapta (Weekly Advance)"
    override val betonFull = "Beton (Monthly Salary)"
    override val staffBalancePreview = "Current month remaining balance:"
    override val quickNotesGeneral = listOf("Electricity", "Tea & Snacks", "Transport", "Party", "Somiti", "Carry Bags")
    override val recordExpenseButton = "Save Expense"
    override val recordPayoutButton = "Save Staff Payout"
    override val todayExpenseListTitle = "Today's Expenses"
    override val noExpensesToday = "No expenses recorded today"
    override val expenseSavedMsg = "Expense saved"
    override val saleSavedMsg = "Sale recorded"
    override val payoutSavedMsg = "Staff payout saved in Staff ledger only"
    override val autoDeductHint = "Staff salary and shapta are tracked only in the Staff section — they are NOT subtracted from Today's Sales, Expenses, or Cash in Hand."
    override val staffTabTitle = "Staff Salary & Shapta"
    override val addStaffButton = "Add Staff"
    override val editStaffTitle = "Edit Staff Member"
    override val addStaffTitle = "Add Staff Member"
    override val staffNameLabel = "Staff Name"
    override val staffPhoneLabel = "Phone Number"
    override val staffRoleLabel = "Role / Designation"
    override val monthlySalaryLabel = "Fixed Monthly Salary (৳)"
    override val totalPayrollLabel = "Total Payroll"
    override val totalTakenLabel = "Total Taken"
    override val totalRemainingLabel = "Total Remaining"
    override val takenSoFarLabel = "Taken So Far"
    override val remainingPayableLabel = "Remaining Payable"
    override val overdrawnBadge = "Overdrawn"
    override val settledBadge = "Settled"
    override val noStaffTitle = "No staff added yet"
    override val noStaffSubtitle = "Tap \"Add Staff\" to track monthly salaries, shapta advances, and payouts."
    override val staffLedgerTitle = "Monthly Shapta & Beton Ledger"
    override val giveShaptaBeton = "+ Give Shapta / Beton"
    override val noPayoutsThisMonth = "No shapta or beton payouts recorded for this month."
    override val staffSavedMsg = "Staff member saved"
    override val errorStaffNameSalary = "Enter a valid name and monthly salary"
    override val tapToViewLedger = "Tap to view full monthly ledger"
    override val historyTabTitle = "History & Archive"
    override val monthlySummaryTitle = "Monthly Summary"
    override val monthlySales = "Total Sales"
    override val monthlyExpenses = "Total Expenses"
    override val monthlyNetCash = "Net Cash"
    override val pickDateButton = "Pick Date"
    override val entriesCountSuffix = "entries"
    override val photosCountSuffix = "photos"
    override val noHistoryTitle = "No records for this month"
    override val noHistorySubtitle = "Switch months or start adding entries in Today's Sheet."
    override val dailyBreakdownTitle = "Daily Breakdown"
    override val attachPhotoButton = "Attach Photo"
    override val noDataForSelectedDate = "No entries or photos found for this date."
    override val settingsTabTitle = "Settings"
    override val profileSectionTitle = "Your Profile"
    override val saveNameButton = "Update Name"
    override val nameUpdatedMsg = "Your name has been updated"
    override val languageSectionTitle = "Language (ভাষা)"
    override val securitySectionTitle = "Shop Security Password"
    override val currentPasswordLabel = "Current Password"
    override val newPasswordLabel = "New Password"
    override val confirmNewPasswordLabel = "Confirm New Password"
    override val changePasswordButton = "Change Password"
    override val passwordChangedMsg = "Shop password updated successfully"
    override val errorCurrentPasswordWrong = "Current password is incorrect"
    override val errorPasswordTooShort = "Password must be at least 4 characters"
    override val errorPasswordMismatch = "New passwords do not match"
    override val cloudSyncTitle = "Cloud Sync (Firebase Config)"
    override val cloudSyncSubtitle = "Built-in Firebase Cloud Sync is active automatically. You can optionally paste a different Firebase Web Config JSON below."
    override val firebaseConfigLabel = "Firebase Web Config JSON"
    override val firebaseConfigHint = """{"apiKey":"...","projectId":"...","authDomain":"..."}"""
    override val connectCloudButton = "Connect & Sync"
    override val syncNowButton = "Sync Now"
    override val disconnectCloudButton = "Disconnect"
    override val cloudConnectedMsg = "Cloud sync enabled"
    override val cloudDisconnectedMsg = "Disconnected from cloud (Local Mode)"
    override val cloudInvalidConfigMsg = "Enter valid Firebase Config JSON (apiKey and projectId required)"
    override val syncSuccessMsg = "Synced with cloud successfully"
    override val syncFailedMsg = "Sync failed — check internet or Firestore rules"
    override val lastSyncedPrefix = "Last synced:"
    override val neverSynced = "Not synced yet"
    override val cloudinarySectionTitle = "Cloudinary Photo Upload (Optional)"
    override val cloudinaryCloudNameLabel = "Cloud Name"
    override val cloudinaryPresetLabel = "Unsigned Upload Preset"
    override val saveCloudinaryButton = "Save Cloudinary Settings"
    override val cloudinarySavedMsg = "Cloudinary settings saved"
    override val cloudinaryHint = "Optional: upload compressed khata photos to Cloudinary instead of storing base64 in Firestore."
    override val backupSectionTitle = "Backup & Restore"
    override val exportBackupButton = "Export Backup (JSON)"
    override val importBackupButton = "Import Backup"
    override val exportSuccessMsg = "Backup file ready to share/save"
    override val importSuccessMsg = "Backup restored successfully"
    override val importFailedMsg = "Could not parse backup file"
    override val lockAppButton = "Lock App"
    override val lockAppSubtitle = "Require password on next visit"
    override val entriesUnit = ""
    // Multi-Item Sale, Return & Exchange
    override val addAnotherItem = "+ Add Another Item"
    override val addToListButton = "Add to List"
    override val totalAmountLabel = "Total Amount (৳)"
    override val selectedItemsLabel = "Selected Items"
    override val itemAddedHint = "Item added to list"
    override val returnLabel = "Return"
    override val returnBadge = "Return"
    override val refundAmountLabel = "Refund Amount (৳)"
    override val returnSavedMsg = "Return entry saved"
    override val editReturnTitle = "Edit Return"
    override val filterReturns = "Returns"
    override val saveAndNextReturnButton = "Save & Next"
    override val exchangeLabel = "Exchange"
    override val exchangeBadge = "Exchange"
    override val returnedItemSection = "Returned Item(s)"
    override val newGivenItemSection = "New Given Item(s)"
    override val priceDiffLabel = "Price Difference"
    override val diffCustomerPaid = "Customer Paid (+৳)"
    override val diffRefunded = "Refunded (-৳)"
    override val diffEven = "Even (৳0)"
    override val exchangeSavedMsg = "Exchange entry saved"
    override val editExchangeTitle = "Edit Exchange"
    override val filterExchanges = "Exchanges"
    override val saveAndNextExchangeButton = "Save & Next"
    override val errorAddItemRequired = "Add at least one item"
    // Multi-Device User Profiles & Logged-in Devices
    override val devicesSectionTitle = "User Profile & Logged-in Devices"
    override val myProfileTitle = "My Profile"
    override val thisDeviceBadge = "This Device"
    override val allDevicesTitle = "All Logged-in Devices"
    override val changePhotoButton = "Change Photo"
    override val chooseFromGallery = "Choose from Gallery"
    override val takeProfilePhoto = "Take Photo"
    override val editDeviceTitle = "Edit Device Profile"
    override val deviceLabelInput = "User / Device Name"
    override val removeDeviceButton = "Remove Device"
    override val confirmRemoveDevice = "Remove this device from the synced device list?"
    override val deviceUpdatedMsg = "Device profile updated"
    override val profilePhotoUpdatedMsg = "Profile photo updated"
    override val deviceRemovedMsg = "Device removed from list"
    override val noOtherDevices = "No other devices connected yet"
    override val deviceOnline = "Online"
    override val removePhotoButton = "Remove Photo"
}

fun stringsFor(lang: AppLanguage): AppStrings = if (lang == AppLanguage.BN) BengaliStrings else EnglishStrings
