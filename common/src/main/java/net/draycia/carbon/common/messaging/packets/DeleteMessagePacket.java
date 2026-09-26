/*
 * CarbonChat
 *
 * Copyright (c) 2024 Josua Parks (Vicarious)
 *                    Contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */
package net.draycia.carbon.common.messaging.packets;

import io.netty.buffer.ByteBuf;
import java.util.UUID;
import org.jetbrains.annotations.NotNull;

public final class DeleteMessagePacket extends CarbonPacket {

    private byte[] signature;

    public DeleteMessagePacket(final @NotNull UUID sender, final byte[] signature) {
        super(sender);
        this.signature = signature.clone();
    }

    public DeleteMessagePacket(final @NotNull UUID sender, final @NotNull ByteBuf data) {
        super(sender);
        this.read(data);
    }

    public byte[] signature() {
        return this.signature.clone();
    }

    @Override
    public void read(final ByteBuf buffer) {
        final int length = this.readVarInt(buffer);
        this.signature = new byte[length];
        buffer.readBytes(this.signature);
    }

    @Override
    public void write(final ByteBuf buffer) {
        this.writeVarInt(this.signature.length, buffer);
        buffer.writeBytes(this.signature);
    }

}
