
package com.findit.ai.data.remote

import android.content.Context
import android.net.Uri
import android.webkit.MimeTypeMap
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.FileNotFoundException
import java.io.IOException
import java.net.ConnectException
import java.net.HttpURLConnection
import java.net.SocketException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.net.URL
import java.util.UUID

class CloudinaryImageService {

    private val cloudName = "bejxtfzs"
    private val uploadPreset = "findit_items_unsigned"

    private class CloudinaryUploadException(
        message: String
    ) : Exception(message)

    suspend fun uploadImage(
        context: Context,
        imageUri: Uri
    ): String = withContext(Dispatchers.IO) {

        var connection: HttpURLConnection? = null

        try {
            val boundary = "----FindItAI${UUID.randomUUID()}"

            connection = URL(
                "https://api.cloudinary.com/v1_1/$cloudName/image/upload"
            ).openConnection() as HttpURLConnection

            connection.requestMethod = "POST"
            connection.doOutput = true
            connection.doInput = true
            connection.useCaches = false
            connection.connectTimeout = 30000
            connection.readTimeout = 60000

            connection.setRequestProperty(
                "Content-Type",
                "multipart/form-data; boundary=$boundary"
            )

            val contentType = context.contentResolver
                .getType(imageUri) ?: "image/jpeg"

            val extension = MimeTypeMap.getSingleton()
                .getExtensionFromMimeType(contentType) ?: "jpg"

            connection.outputStream.use { output ->

                fun writeText(value: String) {
                    output.write(value.toByteArray(Charsets.UTF_8))
                }

                // Upload preset
                writeText("--$boundary\r\n")
                writeText(
                    "Content-Disposition: form-data; name=\"upload_preset\"\r\n\r\n"
                )
                writeText("$uploadPreset\r\n")

                // Image file
                writeText("--$boundary\r\n")
                writeText(
                    "Content-Disposition: form-data; name=\"file\"; filename=\"item_${UUID.randomUUID()}.$extension\"\r\n"
                )
                writeText("Content-Type: $contentType\r\n\r\n")

                val inputStream = context.contentResolver
                    .openInputStream(imageUri)
                    ?: throw CloudinaryUploadException(
                        "Unable to read the selected image. Please select it again."
                    )

                inputStream.use { input ->
                    input.copyTo(output)
                }

                writeText("\r\n--$boundary--\r\n")
            }

            val responseCode = connection.responseCode

            val responseText = (
                    if (responseCode in 200..299) {
                        connection.inputStream
                    } else {
                        connection.errorStream
                    }
                    )?.bufferedReader()?.use { it.readText() }

            if (responseCode !in 200..299) {
                val message = when (responseCode) {
                    400 -> "Invalid image or upload request. Please try another image."
                    401, 403 -> "Image upload is currently unavailable. Please try again later."
                    413 -> "The selected image is too large. Please choose a smaller image."
                    429 -> "Too many upload attempts. Please try again later."
                    else -> "Image upload failed. Please try again."
                }

                throw CloudinaryUploadException(message)
            }

            val json = responseText?.let {
                JSONObject(it)
            } ?: throw CloudinaryUploadException(
                "Empty response from image server. Please try again."
            )

            json.optString("secure_url")
                .takeIf { it.isNotBlank() }
                ?: throw CloudinaryUploadException(
                    "Image upload was unsuccessful. Please try again."
                )

        } catch (e: CancellationException) {
            throw e

        } catch (e: CloudinaryUploadException) {
            throw e

        } catch (e: UnknownHostException) {
            throw CloudinaryUploadException(
                "No internet connection. Please check your network and try again."
            )

        } catch (e: SocketTimeoutException) {
            throw CloudinaryUploadException(
                "Image upload timed out. Please try again."
            )

        } catch (e: ConnectException) {
            throw CloudinaryUploadException(
                "Unable to connect to the image server. Please check your internet connection."
            )

        } catch (e: SocketException) {
            throw CloudinaryUploadException(
                "Network connection interrupted. Please try again."
            )

        } catch (e: FileNotFoundException) {
            throw CloudinaryUploadException(
                "Unable to access the selected image. Please select it again."
            )

        } catch (e: IOException) {
            throw CloudinaryUploadException(
                "Unable to upload the image. Please check your internet connection and try again."
            )

        } catch (e: SecurityException) {
            throw CloudinaryUploadException(
                "Permission to access the selected image was denied."
            )

        } catch (e: Exception) {
            throw CloudinaryUploadException(
                "Something went wrong while uploading the image. Please try again."
            )

        } finally {
            connection?.disconnect()
        }
    }
}
