package si.um.feri.easyreader.utils;

public class Constants {
    public static final String fullName = "EasyReader";

    // App info
    private static final int appVerMajor = 1;
    private static final int appVerMinor = 0;
    private static final int appVerPatch = 0;
    public static final String appVer =  appVerMajor + "." + appVerMinor +  "." + appVerPatch;
    public static final String appBuild = "20230310";

    // File direktorij
    public static final String DIRECTORY_ROOT = "ERFiles";
    public static final String DIRECTORY_SYSTEM = "System";
    public static final String DIRECTORY_PICTURES = "Pictures";
    public static final String DIRECTORY_LOG = "Log";

    public static final String FILE_PREFIX_LOG = "LOG_";
    public static final String FILE_PREFIX_LOG_ERR = "LOG_ERR_";

    public static final int LOG_TYPE_INFO = 0;
    public static final int LOG_TYPE_VERBOSE = 1;
    public static final int LOG_TYPE_DEBUG = 2;
    public static final int LOG_TYPE_WARNING = 3;
    public static final int LOG_TYPE_ERROR = 4;

    public static final String TRUE = "1";
    public static final String FALSE = "0";
    public static final String STRING_EMPTY = "";

    /** Intent extra z uporabniškim imenom prijavljenega uporabnika (seja). */
    public static final String EXTRA_UPORABNIK = "extra_uporabnik";
    public static final int INVALID_VALUE = -1;

    public static final String fileDTFormat = "yyyyMMdd_HHmmss";
    public static final String fileDFormat = "yyyyMMdd";
    public static final String dateTimeFormat_android = "dd.MM.yyyy kk:mm:ss";
    public static final String dateFormat_android = "dd.MM.yyyy";
    public static final String dateTimeFormat_sqlite = "yyyy-MM-dd HH:mm:ss";
    public static final String dateFormat_sqlite = "yyyy-MM-dd";
    public static final String dateTimeFormat_XML = "yyyy-MM-dd'T'HH:mm:ssZ";
    public static final String dateTimeFormat_XML_noZone = "yyyy-MM-dd'T'HH:mm:ss";
    public static final String dateTimeFormat_XML_mili = "yyyy-MM-dd'T'HH:mm:ss.sssZ";
    public static final String timeFormat_android = "kk:mm:ss";
    public static final String timeNoSecFormat_android = "kk:mm";

}
