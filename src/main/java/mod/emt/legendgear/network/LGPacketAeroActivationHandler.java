package mod.emt.legendgear.network;

import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class LGPacketAeroActivationHandler implements IMessageHandler<LGPacketAeroActivation, IMessage>
{
    @Override
    public IMessage onMessage(LGPacketAeroActivation message, MessageContext ctx)
    {
        LGClientPacketHandler.handleAeroActivation(message);
        return null;
    }
}