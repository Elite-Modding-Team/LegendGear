package mod.emt.legendgear.network;

import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class LGPacketPhoenixActivationHandler implements IMessageHandler<LGPacketPhoenixActivation, IMessage>
{
    @Override
    public IMessage onMessage(LGPacketPhoenixActivation message, MessageContext ctx)
    {
        LGClientPacketHandler.handlePhoenixActivation(message);
        return null;
    }
}