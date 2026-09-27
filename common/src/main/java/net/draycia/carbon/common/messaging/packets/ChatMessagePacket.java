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
import java.time.Instant;
import java.util.UUID;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.chat.SignedMessage;
import net.kyori.adventure.text.Component;
import ninja.egg82.messenger.utils.UUIDUtil;
import org.jetbrains.annotations.NotNull;

public final class ChatMessagePacket extends CarbonPacket {

    // TODO: store item link placeholder components
    private UUID userId;
    private String channelPermission;
    private Key channelKey;
    private String username;
    private Component message;
    private Instant timestamp;
    private long salt;
    private String signedContent;
    private byte[] signature;

    public UUID userId() {
        return this.userId;
    }

    public String channelPermission() {
        return this.channelPermission;
    }

    public Key channelKey() {
        return this.channelKey;
    }

    public String username() {
        return this.username;
    }

    public Component message() {
        return this.message;
    }

    public byte[] signature() {
        return this.signature == null ? null : this.signature.clone();
    }

    public Instant timestamp() {
        return this.timestamp;
    }

    public long salt() {
        return this.salt;
    }

    public String signedContent() {
        return this.signedContent;
    }

    public ChatMessagePacket(final @NotNull UUID sender, final @NotNull ByteBuf data) {
        super(sender);
        this.read(data);
    }

    public ChatMessagePacket() {
        super(UUIDUtil.EMPTY_UUID);
    }

    public ChatMessagePacket(
        final @NotNull UUID serverId,
        final UUID userId,
        final Key channelKey,
        final String username,
        final Component message,
        final SignedMessage signedMessage
    ) {
        super(serverId);
        this.userId = userId;
        this.channelKey = channelKey;
        this.username = username;
        this.message = message;
        if (signedMessage != null && signedMessage.signature() != null) {
            this.timestamp = signedMessage.timestamp();
            this.salt = signedMessage.salt();
            this.signedContent = signedMessage.message();
            this.signature = signedMessage.signature().bytes();
        }
    }

    @Override
    public void read(final io.netty.buffer.@NotNull ByteBuf buffer) {
        this.userId = this.readUUID(buffer);
        this.channelKey = this.readKey(buffer);
        this.username = this.readString(buffer);
        this.message = this.readComponent(buffer);
        if (!buffer.readBoolean()) {
            this.signature = null;
        } else {
            this.timestamp = Instant.ofEpochSecond(buffer.readLong(), buffer.readInt());
            this.salt = buffer.readLong();
            this.signedContent = this.readString(buffer);
            final int signatureLength = this.readVarInt(buffer);
            this.signature = new byte[signatureLength];
            buffer.readBytes(this.signature);
        }
    }

    @Override
    public void write(final io.netty.buffer.@NotNull ByteBuf buffer) {
        this.writeUUID(this.userId, buffer);
        this.writeKey(this.channelKey, buffer);
        this.writeString(this.username, buffer);
        this.writeComponent(this.message, buffer);
        buffer.writeBoolean(this.signature != null);
        if (this.signature != null) {
            buffer.writeLong(this.timestamp.getEpochSecond());
            buffer.writeInt(this.timestamp.getNano());
            buffer.writeLong(this.salt);
            this.writeString(this.signedContent, buffer);
            this.writeVarInt(this.signature.length, buffer);
            buffer.writeBytes(this.signature);
        }
    }

}
