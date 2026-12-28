/*
	https://github.com/DmitriiShamrikov/mslinks
	
	Copyright (c) 2022 Dmitrii Shamrikov

	Licensed under the WTFPL
	You may obtain a copy of the License at
 
	http://www.wtfpl.net/about/
 
	Unless required by applicable law or agreed to in writing, software
	distributed under the License is distributed on an "AS IS" BASIS,
	WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
*/
package mslinks;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.Charset;
import java.util.Arrays;
import org.junit.Test;

import io.ByteReader;
import io.Serializer;
import mslinks.data.CNRLink;
import mslinks.data.ItemIDControl;
import mslinks.data.ItemIDKnownFolder;
import mslinks.data.ItemIDRoot;
import mslinks.data.VolumeID;
import mslinks.extra.ConsoleData;
import mslinks.extra.PropertyStore;

public class ReadTests {
	private static final boolean ENABLE_LOGGING = false;

	private ShellLink createLink(byte[] data) throws IOException, ShellLinkException {
		var serializer = new Serializer<>(new ByteReader(new ByteArrayInputStream(data)), ENABLE_LOGGING);
		serializer.setLittleEndian();
		return new ShellLink(serializer);
	}

	// =====================================
	// === General link properties tests ===
	// =====================================

	@Test
	public void TestLinkProperties() throws IOException, ShellLinkException {
		var link = createLink(ReadTestData.consolelink);

		String expectedTarget = "C:\\linktest\\folder\\pause.bat";

		assertTrue(link.getTargetIdList().canBuildAbsolutePath());
		assertEquals(expectedTarget, link.getTargetIdList().buildPath());
		assertEquals(expectedTarget, link.resolveTarget());
		assertEquals("%SystemRoot%\\System32\\SHELL32.dll", link.getIconLocation());
		assertEquals("cmdarg", link.getCMDArgs());
		assertEquals("C:\\Windows", link.getWorkingDir());
		assertEquals(".\\folder\\pause.bat", link.getRelativePath());
		assertEquals(null, link.getName());
	}

	@Test
	public void TestLinkHeaderProperties() throws IOException, ShellLinkException {
		var link = createLink(ReadTestData.consolelink);
		var header = link.getHeader();

		assertEquals(ShellLinkHeader.SW_SHOWNORMAL, header.getShowCommand());
		assertEquals(128, header.getIconIndex());
		assertEquals(20, header.getFileSize());
		assertEquals("21:09:50 13.06.2022", header.getWriteTime().toString());
		assertEquals("21:09:55 13.06.2022", header.getAccessTime().toString());
		assertEquals("21:09:18 13.06.2022", header.getCreationTime().toString());
	}

	@Test
	public void TestLinkFlags() throws IOException, ShellLinkException {
		var link = createLink(ReadTestData.consolelink);
		var flags = link.getHeader().getLinkFlags();

		assertTrue(flags.hasLinkTargetIDList());
		assertTrue(flags.hasLinkInfo());
		assertFalse(flags.hasName());
		assertTrue(flags.hasRelativePath());
		assertTrue(flags.hasWorkingDir());
		assertTrue(flags.hasArguments());
		assertTrue(flags.hasIconLocation());
		assertTrue(flags.isUnicode());
		assertFalse(flags.forceNoLinkInfo());
		assertFalse(flags.hasExpString());
		assertFalse(flags.runInSeparateProcess());
		assertFalse(flags.hasDarwinID());
		assertFalse(flags.runAsUser());
		assertFalse(flags.hasExpIcon());
		assertFalse(flags.noPidlAlias());
		assertFalse(flags.runWithShimLayer());
		assertFalse(flags.forceNoLinkTrack());
		assertTrue(flags.enableTargetMetadata());
		assertFalse(flags.disableLinkPathTracking());
		assertFalse(flags.disableKnownFolderTracking());
		assertFalse(flags.disableKnownFolderAlias());
		assertFalse(flags.allowLinkToLink());
		assertFalse(flags.unaliasOnSave());
		assertFalse(flags.preferEnvironmentPath());
		assertFalse(flags.keepLocalIDListForUNCTarget());
	}

	@Test
	public void TestFileAttributesFlags() throws IOException, ShellLinkException {
		var link = createLink(ReadTestData.consolelink);
		var flags = link.getHeader().getFileAttributesFlags();

		assertFalse(flags.isReadonly());
		assertFalse(flags.isHidden());
		assertFalse(flags.isSystem());
		assertFalse(flags.isDirecory());
		assertTrue(flags.isArchive());
		assertFalse(flags.isNormal());
		assertFalse(flags.isTemporary());
		assertFalse(flags.isSparseFile());
		assertFalse(flags.isReparsePoint());
		assertFalse(flags.isCompressed());
		assertFalse(flags.isOffline());
		assertFalse(flags.isNotContentIndexed());
		assertFalse(flags.isEncypted());
	}

	@Test
	public void TestLinkInfo() throws IOException, ShellLinkException {
		var link = createLink(ReadTestData.consolelink);
		var linkInfo = link.getLinkInfo();

		assertEquals("C:\\linktest\\folder\\pause.bat", linkInfo.buildPath());
		assertEquals("C:\\linktest\\folder\\pause.bat", linkInfo.getLocalBasePath());
		assertEquals(null, linkInfo.getCommonPathSuffix());
		assertNull(linkInfo.getCommonNetworkRelativeLink());

		var vid = linkInfo.getVolumeID();
		assertEquals(VolumeID.DRIVE_FIXED, vid.getDriveType());
		assertEquals(-159486725, vid.getSerialNumber());
		assertEquals("", vid.getLabel());
	}

	// =====================================
	// ======= Extra stuff tests ===========
	// =====================================

	@Test
	public void TestConsoleProperties() throws IOException, ShellLinkException {
		var link = createLink(ReadTestData.consolelink);
		var consoleData = link.getConsoleData();

		int[] colors = {
			ConsoleData.rgb(12, 12, 12),
			ConsoleData.rgb(0, 55, 218),
			ConsoleData.rgb(19, 161, 14),
			ConsoleData.rgb(58, 150, 221),
			ConsoleData.rgb(197, 15, 31),
			ConsoleData.rgb(136, 23, 152),
			ConsoleData.rgb(193, 156, 0),
			ConsoleData.rgb(204, 204, 204),
			ConsoleData.rgb(118, 118, 118),
			ConsoleData.rgb(59, 120, 255),
			ConsoleData.rgb(22, 198, 12),
			ConsoleData.rgb(97, 214, 214),
			ConsoleData.rgb(231, 72, 86),
			ConsoleData.rgb(180, 0, 158),
			ConsoleData.rgb(249, 241, 165),
			ConsoleData.rgb(242, 242, 242),
		};
		assertArrayEquals(colors, consoleData.getColorTable());

		assertEquals(2, consoleData.getTextColor());
		assertEquals(0, consoleData.getTextBackground());
		assertEquals(5, consoleData.getPopupTextColor());
		assertEquals(15, consoleData.getPopupTextBackground());

		assertEquals(80, consoleData.getBufferSize().getX());
		assertEquals(9000, consoleData.getBufferSize().getY());
		assertEquals(80, consoleData.getWindowSize().getX());
		assertEquals(20, consoleData.getWindowSize().getY());
		assertEquals(0, consoleData.getWindowPos().getX());
		assertEquals(0, consoleData.getWindowPos().getY());

		assertEquals(18, consoleData.getFontSize());
		assertEquals(ConsoleData.Font.LucidaConsole, consoleData.getFont());
		assertEquals(ConsoleData.CursorSize.Small, consoleData.getCursorSize());

		assertEquals(50, consoleData.getHistorySize());
		assertEquals(4, consoleData.getHistoryBuffers());

		var flags = consoleData.getConsoleFlags();
		assertFalse(flags.isBoldFont());
		assertFalse(flags.isFullscreen());
		assertTrue(flags.isQuickEdit());
		assertTrue(flags.isInsertMode());
		assertTrue(flags.isAutoPosition());
		assertFalse(flags.isHistoryDup());
	}

	@Test
	public void TestExtras() throws IOException, ShellLinkException {
		var link = createLink(ReadTestData.consolelink);
		
		var env = link.getEnvironmentVariable();
		assertEquals("", env.getVariable());

		var tracker = link.getTracker();
		assertEquals("desktop-4c56d9j", tracker.getNetbiosName());

		var vista = link.getVistaIDList();
		assertEquals("", vista.toString());
	}

	// =====================================
	// ======= Special cases tests =========
	// =====================================

	@Test
	public void TestRunAsAdmin() throws IOException, ShellLinkException {
		var link = createLink(ReadTestData.consolelink_admin);
		var flags = link.getHeader().getLinkFlags();
		assertTrue(flags.runAsUser());
	}

	@Test
	public void TestExeLinkProperties() throws IOException, ShellLinkException {
		var link = createLink(ReadTestData.exelink);

		String expectedTarget = "C:\\Program Files\\7-Zip\\7zFM.exe";

		assertTrue(link.getTargetIdList().canBuildAbsolutePath());
		assertEquals(expectedTarget, link.getTargetIdList().buildPath());
		assertEquals(expectedTarget, link.resolveTarget());
		assertEquals(null, link.getIconLocation());
		assertEquals("C:\\Program Files\\7-Zip", link.getWorkingDir());
		assertEquals("..\\Program Files\\7-Zip\\7zFM.exe", link.getRelativePath());
	}

	@Test
	public void TestMediaFileLinkProperties() throws IOException, ShellLinkException {
		var link = createLink(ReadTestData.textfilelink);

		String expectedTarget = "C:\\linktest\\folder\\textfile.txt";

		assertTrue(link.getTargetIdList().canBuildAbsolutePath());
		assertEquals(expectedTarget, link.getTargetIdList().buildPath());
		assertEquals(expectedTarget, link.resolveTarget());
		assertEquals(null, link.getIconLocation());
		assertEquals("C:\\linktest\\folder", link.getWorkingDir());
		assertEquals(".\\folder\\textfile.txt", link.getRelativePath());
	}

	@Test
	public void TestUnicodePath() throws IOException, ShellLinkException {
		var link = createLink(ReadTestData.unicodetest);

		String expectedTarget = "C:\\linktest\\folder\\\u03B1\u03B1\u03B1.txt";

		assertTrue(link.getTargetIdList().canBuildAbsolutePath());
		assertEquals(expectedTarget, link.getTargetIdList().buildPath());
		assertEquals(expectedTarget, link.resolveTarget());
	}

	@Test
	public void TestNetworkSharePath() throws IOException, ShellLinkException {
		var link = createLink(ReadTestData.sharedfilelink);
		var header = link.getHeader();
		var linkInfo = link.getLinkInfo();

		String expectedTarget = "\\\\LAPTOP\\SHARE\\testfile.txt";

		assertFalse(header.getLinkFlags().hasLinkTargetIDList());
		assertNull(link.getTargetIdList());

		assertTrue(header.getLinkFlags().hasLinkInfo());
		assertNotNull(linkInfo);

		assertEquals(expectedTarget, linkInfo.buildPath());
		assertEquals(expectedTarget, link.resolveTarget());
	}

	@Test
	public void TestNetworkShareLinkProperties() throws IOException, ShellLinkException {
		var link = createLink(ReadTestData.sharedfilelink);
		var linkInfo = link.getLinkInfo();

		assertNull(linkInfo.getVolumeID());
		assertEquals(null, linkInfo.getLocalBasePath());
		assertEquals("testfile.txt", linkInfo.getCommonPathSuffix());

		var netLink = linkInfo.getCommonNetworkRelativeLink();
		assertNotNull(netLink);
		assertEquals(CNRLink.WNNC_NET_DECORB, netLink.getNetworkType());
		assertEquals("\\\\LAPTOP\\SHARE", netLink.getNetName());
		assertEquals(null, netLink.getDeviceName());
	}

	@Test
	public void TestNetworkDrivePath() throws IOException, ShellLinkException {
		var link = createLink(ReadTestData.networkdrivefilelink);

		String expectedTarget = "Z:\\testfile.txt";

		assertTrue(link.getTargetIdList().canBuildAbsolutePath());
		assertEquals(expectedTarget, link.getTargetIdList().buildPath());
		assertEquals(expectedTarget, link.resolveTarget());
	}

	@Test
	public void TestNetworkDriveLinkProperties() throws IOException, ShellLinkException {
		var link = createLink(ReadTestData.networkdrivefilelink);
		var linkInfo = link.getLinkInfo();

		String expectedTarget = "\\\\laptop\\share\\testfile.txt";

		assertNull(linkInfo.getVolumeID());
		assertEquals(null, linkInfo.getLocalBasePath());
		assertEquals("testfile.txt", linkInfo.getCommonPathSuffix());
		assertEquals(expectedTarget, linkInfo.buildPath());

		var netLink = linkInfo.getCommonNetworkRelativeLink();
		assertNotNull(netLink);
		assertEquals(CNRLink.WNNC_NET_DECORB, netLink.getNetworkType());
		assertEquals("\\\\laptop\\share", netLink.getNetName());
		assertEquals("Z:", netLink.getDeviceName());
	}

	@Test
	public void TestNetworkShareUnicodePath() throws IOException, ShellLinkException {
		var link = createLink(ReadTestData.sharedunicodelink);
		var header = link.getHeader();
		var linkInfo = link.getLinkInfo();

		String expectedTarget = "\\\\LAPTOP\\\u0391\u0391\u0391\\\u03B1\u03B1\u03B1.txt";

		assertFalse(header.getLinkFlags().hasLinkTargetIDList());
		assertNull(link.getTargetIdList());

		assertTrue(header.getLinkFlags().hasLinkInfo());
		assertNotNull(linkInfo);

		assertEquals(expectedTarget, linkInfo.buildPath());
		assertEquals(expectedTarget, link.resolveTarget());
	}

	@Test
	public void TestDirectoryLink() throws IOException, ShellLinkException {
		var link = createLink(ReadTestData.directorylink);

		String expectedTarget = "C:\\linktest\\folder\\";

		assertTrue(link.getHeader().getFileAttributesFlags().isDirecory());
		assertTrue(link.getTargetIdList().canBuildAbsolutePath());
		assertEquals(expectedTarget, link.getTargetIdList().buildPath());
		assertEquals(expectedTarget, link.resolveTarget());
	}

	@Test
	public void TestWindowsXPLink() throws IOException, ShellLinkException {
		var link = createLink(ReadTestData.consolelink_winxp);

		String expectedTarget = "C:\\linktest\\folder\\pause.bat";

		assertTrue(link.getTargetIdList().canBuildAbsolutePath());
		assertEquals(expectedTarget, link.getTargetIdList().buildPath());
		assertEquals(expectedTarget, link.resolveTarget());
		assertEquals("%SystemRoot%\\system32\\SHELL32.dll", link.getIconLocation());
		assertEquals(null, link.getCMDArgs());
		assertEquals("C:\\Windows", link.getWorkingDir());
		assertEquals(".\\folder\\pause.bat", link.getRelativePath());
		assertEquals(null, link.getName());
	}

	@Test
	public void TestDesktopScreenLinkWin10() throws IOException, ShellLinkException {
		var link = createLink(ReadTestData.desktop_win10);
		
		String expectedTarget = "<Desktop>\\pause.bat";

		assertFalse(link.getTargetIdList().canBuildAbsolutePath());
		assertTrue(link.getTargetIdList().canBuildPath());
		assertEquals(1, link.getTargetIdList().size());
		assertEquals(expectedTarget, link.getTargetIdList().buildPath());
		assertEquals("C:\\Users\\admin\\Desktop\\pause.bat", link.resolveTarget());
	}

	@Test
	public void TestDesktopFolderLinkWin10() throws IOException, ShellLinkException {
		var link = createLink(ReadTestData.desktop_win10_folder);
		
		String expectedTarget = "<Desktop>\\pause.bat";

		assertFalse(link.getTargetIdList().canBuildAbsolutePath());
		assertTrue(link.getTargetIdList().canBuildPath());
		assertEquals(3, link.getTargetIdList().size());
		assertEquals(expectedTarget, link.getTargetIdList().buildPath());
		assertEquals("C:\\Users\\admin\\Desktop\\pause.bat", link.resolveTarget());
	}

	@Test
	public void TestDesktopScreenLinkWinXP() throws IOException, ShellLinkException {
		var link = createLink(ReadTestData.desktop_winxp);
		
		String expectedTarget = "<Desktop>\\pause.bat";
		String absoluteTarget = "C:\\Documents and Settings\\admin\\\u0420\u0430\u0431\u043e\u0447\u0438\u0439 \u0441\u0442\u043e\u043b\\pause.bat";
		absoluteTarget = new String(absoluteTarget.getBytes(Charset.forName("windows-1251")));

		assertFalse(link.getTargetIdList().canBuildAbsolutePath());
		assertTrue(link.getTargetIdList().canBuildPath());
		assertEquals(1, link.getTargetIdList().size());
		assertEquals(expectedTarget, link.getTargetIdList().buildPath());
		assertEquals(absoluteTarget, link.resolveTarget());
	}

	@Test
	public void TestDesktopFolderLinkWinXP() throws IOException, ShellLinkException {
		var link = createLink(ReadTestData.desktop_winxp_folder);
		
		String expectedTarget = "C:\\Documents and Settings\\admin\\\u0420\u0430\u0431\u043e\u0447\u0438\u0439 \u0441\u0442\u043e\u043b\\pause.bat";

		assertTrue(link.getTargetIdList().canBuildAbsolutePath());
		assertTrue(link.getTargetIdList().canBuildPath());
		assertEquals(6, link.getTargetIdList().size());
		assertEquals(expectedTarget, link.getTargetIdList().buildPath());
		assertEquals(expectedTarget, link.resolveTarget());
	}

	@Test
	public void TestDocumentsLinkWin10() throws IOException, ShellLinkException {
		var link = createLink(ReadTestData.documents_win10);
		
		String expectedTarget = "<LocalDocuments>\\pause.bat";

		assertFalse(link.getTargetIdList().canBuildAbsolutePath());
		assertTrue(link.getTargetIdList().canBuildPath());
		assertEquals(3, link.getTargetIdList().size());
		assertEquals(expectedTarget, link.getTargetIdList().buildPath());
		assertEquals("C:\\Users\\admin\\Documents\\pause.bat", link.resolveTarget());
	}

	@Test
	public void TestDocumentsLinkWinXP() throws IOException, ShellLinkException {
		var link = createLink(ReadTestData.documents_winxp);
		
		String expectedTarget = "<Documents>\\pause.bat";
		String absoluteTarget = "C:\\Documents and Settings\\admin\\\u041c\u043e\u0438 \u0434\u043e\u043a\u0443\u043c\u0435\u043d\u0442\u044b\\pause.bat";
		absoluteTarget = new String(absoluteTarget.getBytes(Charset.forName("windows-1251")));

		assertFalse(link.getTargetIdList().canBuildAbsolutePath());
		assertTrue(link.getTargetIdList().canBuildPath());
		assertEquals(2, link.getTargetIdList().size());
		assertEquals(expectedTarget, link.getTargetIdList().buildPath());
		assertEquals(absoluteTarget, link.resolveTarget());
	}

	@Test
	public void TestDownloadsLinkWin10() throws IOException, ShellLinkException {
		var link = createLink(ReadTestData.downloads_win10);
		
		String expectedTarget = "<LocalDownloads>\\pause.bat";

		assertFalse(link.getTargetIdList().canBuildAbsolutePath());
		assertTrue(link.getTargetIdList().canBuildPath());
		assertEquals(3, link.getTargetIdList().size());
		assertEquals(expectedTarget, link.getTargetIdList().buildPath());
		assertEquals("C:\\Users\\admin\\Downloads\\pause.bat", link.resolveTarget());
	}

	@Test
	public void TestDownloadsLinkWinXP() throws IOException, ShellLinkException {
		var link = createLink(ReadTestData.downloads_winxp);
		
		String expectedTarget = "<Documents>\\Downloads\\pause.bat";
		String absoluteTarget = "C:\\Documents and Settings\\admin\\\u041c\u043e\u0438 \u0434\u043e\u043a\u0443\u043c\u0435\u043d\u0442\u044b\\Downloads\\pause.bat";
		absoluteTarget = new String(absoluteTarget.getBytes(Charset.forName("windows-1251")));

		assertFalse(link.getTargetIdList().canBuildAbsolutePath());
		assertTrue(link.getTargetIdList().canBuildPath());
		assertEquals(3, link.getTargetIdList().size());
		assertEquals(expectedTarget, link.getTargetIdList().buildPath());
		assertEquals(absoluteTarget, link.resolveTarget());
	}

	@Test
	public void TestEnvVariableLink() throws IOException, ShellLinkException {
		var link = createLink(ReadTestData.envvarlink);

		assertTrue(link.getHeader().getLinkFlags().hasExpString());
		assertFalse(link.getHeader().getLinkFlags().preferEnvironmentPath());
		assertNotNull(link.getEnvironmentVariable());
		assertEquals("C:\\%test%\\pause.bat", link.getEnvironmentVariable().getVariable());
	}

	@Test
	public void TestUserfolderLinkFileVista() throws IOException, ShellLinkException {
		var link = createLink(ReadTestData.userfolderlink_file_vista);

		assertTrue(link.getHeader().getLinkFlags().hasLinkTargetIDList());
		assertEquals(ItemIDControl.class, link.getTargetIdList().get(1).getClass());
		assertTrue(((ItemIDControl)link.getTargetIdList().get(1)).getIsFile());
		assertEquals("<UserFolder>\\ntuser.dat.LOG1", link.getTargetIdList().buildPath());
		assertEquals("C:\\Users\\admin\\ntuser.dat.LOG1", link.resolveTarget());
	}

	@Test
	public void TestUserfolderLinkFolderVista() throws IOException, ShellLinkException {
		var link = createLink(ReadTestData.userfolderlink_folder_vista);

		assertTrue(link.getHeader().getLinkFlags().hasLinkTargetIDList());
		assertEquals(ItemIDControl.class, link.getTargetIdList().get(1).getClass());
		assertFalse(((ItemIDControl)link.getTargetIdList().get(1)).getIsFile());
		assertEquals("<UserFolder>\\AppData\\Roaming\\pause.bat", link.getTargetIdList().buildPath());
		assertEquals("C:\\Users\\admin\\AppData\\Roaming\\pause.bat", link.resolveTarget());
	}

	@Test
	public void TestUserfolderLinkFileWin11() throws IOException, ShellLinkException {
		var link = createLink(ReadTestData.userfolderlink_file_win11);

		assertTrue(link.getHeader().getLinkFlags().hasLinkTargetIDList());
		assertEquals(ItemIDControl.class, link.getTargetIdList().get(1).getClass());
		assertTrue(((ItemIDControl)link.getTargetIdList().get(1)).getIsFile());
		assertEquals("<UserFolder>\\NTUSER.DAT", link.getTargetIdList().buildPath());
		assertEquals("C:\\Users\\admin\\NTUSER.DAT", link.resolveTarget());
	}

	@Test
	public void TestUserfolderLinkFolderWin11() throws IOException, ShellLinkException {
		var link = createLink(ReadTestData.userfolderlink_folder_win11);

		assertTrue(link.getHeader().getLinkFlags().hasLinkTargetIDList());
		assertEquals(ItemIDControl.class, link.getTargetIdList().get(1).getClass());
		assertFalse(((ItemIDControl)link.getTargetIdList().get(1)).getIsFile());
		assertEquals("<UserFolder>\\AppData\\", link.getTargetIdList().buildPath());
		assertEquals("C:\\Users\\admin\\AppData", link.resolveTarget());
	}

	@Test
	public void TestKnownFolderLink() throws IOException, ShellLinkException {
		var link = createLink(ReadTestData.knownfolderlink);

		assertTrue(link.getHeader().getLinkFlags().hasLinkTargetIDList());
		assertEquals(ItemIDRoot.class, link.getTargetIdList().get(0).getClass());
		assertEquals(ItemIDKnownFolder.class, link.getTargetIdList().get(1).getClass());
		assertEquals("<Downloads>\\pause.bat", link.getTargetIdList().buildPath());
		assertEquals("C:\\Users\\admin\\Downloads\\pause.bat", link.resolveTarget());
	}

	// ============================
	// === Malformed data tests ===
	// ============================

	private static final int HEADER_SIZE = 0x4c;
	private static final int LINK_FLAGS_OFFSET = 0x14;
	private static final int HAS_LINK_TARGET_ID_LIST = 0x1;
	private static final int HAS_LINK_INFO = 0x2;
	private static final int IS_UNICODE = 0x80;

	// header of a real link followed by the given data, link flags are replaced
	private byte[] createLinkData(int linkFlags, int... ints) throws IOException {
		byte[] header = Arrays.copyOf(ReadTestData.textfilelink, HEADER_SIZE);
		ByteBuffer.wrap(header).order(ByteOrder.LITTLE_ENDIAN).putInt(LINK_FLAGS_OFFSET, linkFlags);

		var data = new ByteArrayOutputStream();
		data.write(header);
		for (int value : ints)
			data.write(ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putInt(value).array());
		return data.toByteArray();
	}

	// the sizes and the offsets below are read from the file, they should not be trusted beyond the end of the file

	@Test(expected = IOException.class, timeout = 10000)
	public void TestUnknownExtraBlockSizeBeyondEndOfFile() throws IOException, ShellLinkException {
		// extra data block with unknown signature that declares ~2GB of data, followed by 8 bytes
		createLink(createLinkData(IS_UNICODE, 0x7ffffff7, 0xa00000ff, 0, 0, 0));
	}

	// without the end of file check this takes a few seconds even on an in-memory stream, hence the short timeout
	@Test(expected = IOException.class, timeout = 2000)
	public void TestLinkInfoOffsetBeyondEndOfFile() throws IOException, ShellLinkException {
		// link info: size, header size, flags (VolumeIDAndLocalBasePath), volume id offset ~2GB, local base path offset,
		// common network relative link offset, common path suffix offset
		createLink(createLinkData(IS_UNICODE | HAS_LINK_INFO, 28, 28, 1, 0x7fffff00, 28, 0, 28, 0));
	}

	@Test(expected = IOException.class, timeout = 10000)
	public void TestItemIdSizeBeyondEndOfFile() throws IOException, ShellLinkException {
		// id list size, then an item id of unknown type that declares 0x7fff bytes of data, followed by 4 bytes
		var data = new ByteArrayOutputStream();
		data.write(createLinkData(IS_UNICODE | HAS_LINK_TARGET_ID_LIST));
		data.write(new byte[] { (byte)0xff, 0x7f, (byte)0xff, 0x7f, 0, 1, 2, 3, 4 });
		createLink(data.toByteArray());
	}

	@Test(timeout = 10000)
	public void TestReadBytes() throws IOException {
		var serializer = new Serializer<>(new ByteReader(new ByteArrayInputStream(new byte[] { 1, 2, 3, 4 })));
		assertArrayEquals(new byte[] { 1, 2, 3 }, serializer.readBytes(3, "data"));
		assertEquals(3, serializer.getPosition());
	}

	@Test(expected = EOFException.class, timeout = 10000)
	public void TestReadBytesSizeBeyondEndOfFile() throws IOException {
		new Serializer<>(new ByteReader(new ByteArrayInputStream(new byte[] { 1, 2, 3, 4 }))).readBytes(0x7ffffff7, "data");
	}

	@Test(expected = IOException.class, timeout = 10000)
	public void TestReadBytesNegativeSize() throws IOException {
		new Serializer<>(new ByteReader(new ByteArrayInputStream(new byte[] { 1, 2, 3, 4 }))).readBytes(-1, "data");
	}

	// link with a property store block that has one property whose typed value is the given bytes
	private ShellLink createLinkWithProperty(int... valueBytes) throws IOException, ShellLinkException {
		var data = new ByteArrayOutputStream();
		// block size, block signature, storage size, version, format id (16 bytes), property size, property id
		data.write(createLinkData(IS_UNICODE, 0x100, PropertyStore.signature, 0x100, PropertyStore.version, 0, 0, 0, 0, 0x100, 2));
		data.write(0); // reserved
		for (int b : valueBytes)
			data.write(b);
		return createLink(data.toByteArray());
	}

	@Test(expected = IOException.class, timeout = 10000)
	public void TestPropertyVectorLengthBeyondEndOfFile() throws IOException, ShellLinkException {
		// VT_VECTOR | VT_I4, padding, length ~2GB, followed by a single value
		createLinkWithProperty(0x03, 0x10, 0, 0, 0xf0, 0xff, 0xff, 0x7f, 1, 0, 0, 0);
	}

	@Test(expected = IOException.class, timeout = 10000)
	public void TestPropertyArraySizeBeyondEndOfFile() throws IOException, ShellLinkException {
		// VT_ARRAY | VT_I4, padding, type, 1 dimension, dimension size ~2GB, index offset, followed by a single value
		createLinkWithProperty(0x03, 0x20, 0, 0, 3, 0, 0, 0, 1, 0, 0, 0, 0xf0, 0xff, 0xff, 0x7f, 0, 0, 0, 0, 1, 0, 0, 0);
	}

	@Test(expected = ShellLinkException.class, timeout = 10000)
	public void TestPropertyVectorOfValuesWithoutData() throws IOException, ShellLinkException {
		// VT_VECTOR | VT_NULL, padding, length ~2GB: VT_NULL can't be in a vector, its values take no bytes,
		// so the length can't be checked against the file
		createLinkWithProperty(0x01, 0x10, 0, 0, 0xf0, 0xff, 0xff, 0x7f);
	}

	@Test(expected = ShellLinkException.class, timeout = 10000)
	public void TestPropertyVectorOfValuesWithoutDataBeforeTerminalBlock() throws IOException, ShellLinkException {
		// same vector, but the file goes on after it (terminal block), so the end of the file is never reached
		createLinkWithProperty(0x01, 0x10, 0, 0, 0xf0, 0xff, 0xff, 0x7f, 0, 0, 0, 0, 0, 0, 0, 0);
	}

	@Test(expected = ShellLinkException.class, timeout = 10000)
	public void TestPropertyVectorOfTypeNotAllowedInVector() throws IOException, ShellLinkException {
		// VT_VECTOR | VT_DECIMAL, padding, length 1, followed by 16 bytes of a decimal
		createLinkWithProperty(0x0e, 0x10, 0, 0, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 0, 0, 0, 0, 0, 0, 0);
	}

	@Test(expected = ShellLinkException.class, timeout = 10000)
	public void TestPropertyArrayOfTypeNotAllowedInArray() throws IOException, ShellLinkException {
		// VT_ARRAY | VT_I8, padding, type, 1 dimension, dimension size 1, index offset, followed by a single value
		createLinkWithProperty(0x14, 0x20, 0, 0, 0x14, 0, 0, 0, 1, 0, 0, 0, 1, 0, 0, 0, 0, 0, 0, 0, 1, 0, 0, 0, 0, 0, 0, 0);
	}

	@Test(expected = ShellLinkException.class, timeout = 10000)
	public void TestPropertyVectorAndArrayTogether() throws IOException, ShellLinkException {
		// VT_VECTOR | VT_ARRAY | VT_I4, padding, length 1, followed by a single value
		createLinkWithProperty(0x03, 0x30, 0, 0, 1, 0, 0, 0, 1, 0, 0, 0);
	}

	@Test(expected = ShellLinkException.class, timeout = 10000)
	public void TestPropertyVariantOutsideVectorOrArray() throws IOException, ShellLinkException {
		// VT_VARIANT, padding, followed by a VT_I4 value
		createLinkWithProperty(0x0c, 0, 0, 0, 3, 0, 0, 0, 1, 0, 0, 0);
	}

	@Test(timeout = 10000)
	public void TestPropertyVectorOfAllowedType() throws IOException, ShellLinkException {
		var data = new ByteArrayOutputStream();
		// block size, block signature, storage size, version, format id (16 bytes), property size, property id
		data.write(createLinkData(IS_UNICODE, 65, PropertyStore.signature, 53, PropertyStore.version, 0, 0, 0, 0, 25, 2));
		// reserved, VT_VECTOR | VT_I4, padding, length 2, two values, then the terminal property, storage and block
		data.write(new byte[] { 0, 0x03, 0x10, 0, 0, 2, 0, 0, 0, 1, 0, 0, 0, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0 });
		var link = createLink(data.toByteArray());
		assertArrayEquals(new Object[] { 1, 2 }, (Object[])link.getPropertyStore().getPropertyStorage().get(0).get(2));
	}

	@Test(timeout = 10000)
	public void TestMultiArrayGrowsWithValues() {
		var marr = new PropertyStore.MultiArray(new int[] { 0x7ffffff0 }, new int[] { 0 });
		marr.set(1, 5);
		assertEquals(0x7ffffff0, marr.totalSize());
		assertNull(marr.get(0));
		assertEquals(5, marr.get(1));
		assertNull(marr.get(2));
	}

	@Test(expected = IOException.class, timeout = 10000)
	public void TestStringSizeBeyondEndOfFile() throws IOException {
		new ByteReader(new ByteArrayInputStream(new byte[] { 'a', 'b' })).readString(0x7ffffff7);
	}

	@Test(expected = IOException.class, timeout = 10000)
	public void TestUnicodeStringSizeBeyondEndOfFile() throws IOException {
		new ByteReader(new ByteArrayInputStream(new byte[] { 'a', 0, 'b', 0 })).readUnicodeStringNullTerm(0x3ffffff7);
	}
}
