package com.senolys.com3t.service.util;

public class FilePathUtil {


	/**
	 * Remove all folders is there is any from the filepath. Returns the filename with extension
	 * @param projectId
	 * @param filepath
	 * @return
	 */
	public static String  getLocalTempFilename(String projectId, String filepath){
		String [] splits = filepath.split("/");
		return projectId+"-"+splits[splits.length-1];
	}

	/**
	 * Extract if possible file extension.
	 * @param fileName
	 * @return
	 */
	public static String getFileExtension(String fileName) {
		if (fileName == null || fileName.isEmpty()) {
			return "";
		}
		int dotIndex = fileName.lastIndexOf('.');
		// No extension found or dot is the last character
		if (dotIndex == -1 || dotIndex == fileName.length() - 1) {
			return null;
		}
		return fileName.substring(dotIndex + 1);
	}

	/**
	 * Return true if text in fileExtension is xml
	 * @param fileExtension
	 * @return
	 */
	public static boolean isXmlFile(String fileExtension) {
		return fileExtension.equals("xml");
	}

	/**
	 * Return true if text in fileExtension is raw
	 * @param fileExtension
	 * @return
	 */
    public static boolean isRawFile(String fileExtension) {
		return fileExtension.equals("raw");
    }

}
