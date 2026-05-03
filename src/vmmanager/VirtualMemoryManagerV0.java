package vmmanager;

import vmsimulation.BitwiseToolbox;
import vmsimulation.MainMemory;
import vmsimulation.MemoryException;

public class VirtualMemoryManagerV0 {

	MainMemory memory;
	private int numBits;

	private int log2(int x) {
		return (int)(Math.log(x)/Math.log(2));
	}

	private String toBinaryString(int value) {
		String bin = Integer.toBinaryString(value);
		while (bin.length() < numBits) {
			bin = "0" + bin;
		}
		return bin;
	}

	public VirtualMemoryManagerV0(MainMemory memory) throws MemoryException {
		this.memory = memory;
		this.numBits = log2(memory.size());
	}

	public void writeByte(int fourByteBinaryString, byte value) throws MemoryException {
		int physAddr = BitwiseToolbox.extractBits(fourByteBinaryString, 0, numBits - 1);
		memory.writeByte(physAddr, value);
		System.out.println("RAM write: @" + toBinaryString(physAddr) + " <-- " + value);
	}

	public byte readByte(int fourByteBinaryString) throws MemoryException {
		int physAddr = BitwiseToolbox.extractBits(fourByteBinaryString, 0, numBits - 1);
		byte value = memory.readByte(physAddr);
		System.out.println("RAM read: @" + toBinaryString(physAddr) + " --> " + value);
		return value;
	}

	public void printMemoryContent() throws MemoryException {
		for (int i = 0; i < memory.size(); i++) {
			byte val = memory.readByte(i);
			System.out.println(toBinaryString(i) + ": " + val);
		}
	}
}
