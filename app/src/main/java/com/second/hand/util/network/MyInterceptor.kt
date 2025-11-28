package com.second.hand.util.network

import android.os.Build
import android.text.TextUtils
import androidx.collection.ArrayMap
import com.blankj.utilcode.util.*
import com.second.hand.util.Count
import com.second.hand.util.LocalStore
import okhttp3.Interceptor
import okhttp3.Response
import java.util.Locale

/**
 * Created by town
 * Date :  2022/10/21
 * Time : 14:22
 */
class MyInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val builder = request.newBuilder()
        val urlString = "${request.url}curTimeStamp"
        val mParaMap: Map<String, String>? = null
        for (key in needSignHeaderMap(urlString).keys) {
            builder.addHeader(
                key,
                needSignHeaderMap(urlString)[key]!!
            )
        }
        val strSign: String = EncryptUtils.encryptMD5ToString(
            gtStitchingString(
                includePrivateKeyHeaderMap(urlString, mParaMap)
            )
        ).lowercase()


        builder.apply {
            addHeader("ISROOT", DeviceUtils.isDeviceRooted().toString())
            addHeader("SIMULATOR", DeviceUtils.isEmulator().toString())

            addHeader("PLATFORM", "android")
            addHeader("PLATFORMVERSION", "android" + DeviceUtils.getSDKVersionName().toString())
            addHeader("SIGN", strSign)
            builder.addHeader("BUNDLEID", AppUtils.getAppPackageName())
            addHeader("IDFA", "")
            System.getProperty("http.agent")?.let { addHeader("UA", it) }
            addHeader("DEVICEBRAND", DeviceUtils.getManufacturer())
            addHeader("DEVICEMODEL", DeviceUtils.getModel())
            addHeader("DATAVERSION", getDataVersion())
            addHeader(
                "HASSIM",
                PhoneUtils.isSimCardReady().toString()
            )
            addHeader(
                "ISDEVMODE",
                DeviceUtils.isDevelopmentSettingsEnabled()
                    .toString()
            )
            addHeader("VPN", false.toString())
            addHeader("ISM8", isXiaomiMi8.toString())
        }
        val newRequest = builder.build()
        return chain.proceed(newRequest)
    }

    // 判断设备型号是否包含"mi 8"
    // 判断设备厂商是否为Xiaomi
    private val isXiaomiMi8: Boolean
        get() {
            // 判断设备厂商是否为Xiaomi
            if ("xiaomi".equals(Build.MANUFACTURER, ignoreCase = true)) {
                // 获取设备型号
                val model: String = Build.MODEL.lowercase(Locale.ROOT)

                // 判断设备型号是否包含"mi 8"
                if (model.contains("mi 8")) {
                    return true
                }
            }
            return false
        }

    /**
     * 参与加签的字段
     *
     * @param
     * @return
     */
    private fun needSignHeaderMap(urlString: String): Map<String, String> {
        val sortMap: MutableMap<String, String> = ArrayMap()
        sortMap["APPCODE"] = "1000"
        sortMap["VERSION"] = AppUtils.getAppVersionName()
        sortMap["CHANNELCODE"] = "1.0.0"
        sortMap["INNERVERSION"] = "20241127"
        sortMap["TOKEN"] = LocalStore.getStringSync(Count.TOKEN)
        sortMap["T"] = urlString
        sortMap["DEVICEID"] = DeviceUtils.getUniqueDeviceId()
        return sortMap
    }

    private fun includePrivateKeyHeaderMap(
        urlString: String,
        paraMap: Map<String, String>?
    ): Map<String, String> {
        val headerMap: MutableMap<String, String> = ArrayMap()
        needSignHeaderMap(urlString).let { headerMap.putAll(it) }
        headerMap["privatekey"] = "hangzhouhaocai888@#¥"
        if (paraMap != null) {
            headerMap.putAll(paraMap)
        }
        return headerMap
    }

    private fun getDataVersion(): String {
        return "4"
    }

    private fun gtStitchingString(map: Map<String, String>?): String? {
        return if (!map.isNullOrEmpty()) {
            val iterator = map.entries.iterator()
            val array = arrayOfNulls<String>(map.size)
            var i = 0
            while (iterator.hasNext()) {
                val key = iterator.next().key
                array[i] = key
                i++
            }
            val sortArray: Array<String?> = sort(array)
            val stringBuffer = StringBuffer()
            for (k in sortArray.indices) {
                val value = map[sortArray[k]]
                if (!TextUtils.isEmpty(value)) {
                    stringBuffer.append(value)
                }
            }
            stringBuffer.toString()
        } else {
            null
        }
    }


    private fun sort(array: Array<String?>): Array<String?> {
        for (i in 0 until array.size - 1) {
            for (j in i + 1 until array.size) {
                if (array[i].toString() > array[j].toString()) {
                    val temp = array[i]
                    array[i] = array[j]
                    array[j] = temp
                }
            }
        }
        return array
    }

}