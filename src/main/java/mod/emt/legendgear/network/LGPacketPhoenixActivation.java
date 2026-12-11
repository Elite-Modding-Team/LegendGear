package mod.emt.legendgear.network;

import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;

public class LGPacketPhoenixActivation implements IMessage
{
    private boolean charm;

    public LGPacketPhoenixActivation()
    {
    }

    public LGPacketPhoenixActivation(boolean charm)
    {
        this.charm = charm;
    }

    public boolean isCharm()
    {
        return charm;
    }

    @Override
    public void toBytes(ByteBuf buf)
    {
        buf.writeBoolean(charm);
    }

    @Override
    public void fromBytes(ByteBuf buf)
    {
        charm = buf.readBoolean();
    }
}