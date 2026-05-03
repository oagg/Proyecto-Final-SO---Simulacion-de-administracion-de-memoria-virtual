package vmmanager;

import vmsimulation.BackingStore;
import vmsimulation.BitwiseToolbox;
import vmsimulation.MainMemory;
import vmsimulation.MemoryException;

public class VirtualMemoryManagerV1 {

	MainMemory memory;	// The main memory
	BackingStore disk;	// The disk
	Integer pageSize;	// Page size

	private int numRamBits;      // bits to address all of RAM
	private int numDiskBits;     // bits to address all of disk (virtual address size)
	private int offsetBits;      // bits for the offset within a page
	private int vpnBits;         // bits for the virtual page number

	private int pageFaultCount;
	private int transferedByteCount;

	// Page table: index = virtual page number, value = frame number (-1 if not loaded)
	private int[] pageTable;
	private int nextFreeFrame;   // next frame to use (pages go in order: 0, 1, 2, ...)

	// log2(): Convenient function to compute the log2 of an integer;
	private int log2(int x) {
		return (int)(Math.log(x)/Math.log(2));
	}

	// Converts an int to a binary string padded to numBits digits
	private String toBinaryString(int value, int numBits) {
		String bin = Integer.toBinaryString(value);
		while (bin.length() < numBits) {
			bin = "0" + bin;
		}
		return bin;
	}

	// Constructor
	public VirtualMemoryManagerV1(MainMemory memory,
									BackingStore disk,
									Integer pageSize) throws MemoryException {
		this.memory = memory;
		this.disk = disk;
		this.pageSize = pageSize;

		this.offsetBits = log2(pageSize);
		this.numRamBits = log2(memory.size());
		this.numDiskBits = log2(disk.size());
		this.vpnBits = numDiskBits - offsetBits;

		this.pageFaultCount = 0;
		this.transferedByteCount = 0;
		this.nextFreeFrame = 0;

		int numVirtualPages = disk.size() / pageSize;
		this.pageTable = new int[numVirtualPages];
		for (int i = 0; i < numVirtualPages; i++) {
			pageTable[i] = -1; // -1 means not loaded
		}
	}

	// Translate virtual address to physical address, loading page if needed
	private int translate(int virtualAddress, boolean isWrite) throws MemoryException {
		int vpn    = BitwiseToolbox.extractBits(virtualAddress, offsetBits, offsetBits + vpnBits - 1);
		int offset = BitwiseToolbox.extractBits(virtualAddress, 0, offsetBits - 1);

		if (pageTable[vpn] == -1) {
			// Page fault: load page from disk into next free frame
			pageFaultCount++;
			int frame = nextFreeFrame++;
			byte[] page = disk.readPage(vpn);
			transferedByteCount += pageSize;

			// Write each byte of the page into the correct frame in RAM
			int frameStart = frame * pageSize;
			for (int i = 0; i < pageSize; i++) {
				memory.writeByte(frameStart + i, page[i]);
			}
			pageTable[vpn] = frame;
			System.out.println("Bringing page " + vpn + " into frame " + frame);
		} else {
			System.out.println("Page " + vpn + " is in memory");
		}

		int physAddr = pageTable[vpn] * pageSize + offset;
		return physAddr;
	}

	// Method to write a byte to memory given a virtual address
	public void writeByte(int fourByteBinaryString, byte value) throws MemoryException {
		int physAddr = translate(fourByteBinaryString, true);
		memory.writeByte(physAddr, value);
		System.out.println("RAM: @" + toBinaryString(physAddr, numRamBits) + " <-- " + value);
	}

	// Method to read a byte from memory given a virtual address
	public byte readByte(int fourByteBinaryString) throws MemoryException {
		int physAddr = translate(fourByteBinaryString, false);
		byte value = memory.readByte(physAddr);
		System.out.println("RAM: @" + toBinaryString(physAddr, numRamBits) + " --> " + value);
		return value;
	}

	// Method to print all memory content
	public void printMemoryContent() throws MemoryException {
		for (int i = 0; i < memory.size(); i++) {
			byte val = memory.readByte(i);
			System.out.println(toBinaryString(i, numRamBits) + ": " + val);
		}
	}

	// Method to print all disk content
	public void printDiskContent() throws MemoryException {
		int numPages = disk.size() / pageSize;
		for (int i = 0; i < numPages; i++) {
			byte[] page = disk.readPage(i);
			System.out.print("PAGE " + i + ": ");
			for (int j = 0; j < page.length; j++) {
				if (j > 0) System.out.print(",");
				System.out.print(page[j]);
			}
			System.out.println();
		}
	}

	// Method to write back all pages to disk
	public void writeBackAllPagesToDisk() throws MemoryException {
		int numVirtualPages = disk.size() / pageSize;
		for (int vpn = 0; vpn < numVirtualPages; vpn++) {
			if (pageTable[vpn] != -1) {
				int frame = pageTable[vpn];
				int frameStart = frame * pageSize;
				byte[] page = new byte[pageSize];
				for (int i = 0; i < pageSize; i++) {
					page[i] = memory.readByte(frameStart + i);
				}
				disk.writePage(vpn, page);
				transferedByteCount += pageSize;
			}
		}
	}

	// Method to retrieve the page fault count
	public int getPageFaultCount() {
		return pageFaultCount;
	}

	// Method to retrieve the number of bytes transferred between RAM and disk
	public int getTransferedByteCount() {
		return transferedByteCount;
	}
}