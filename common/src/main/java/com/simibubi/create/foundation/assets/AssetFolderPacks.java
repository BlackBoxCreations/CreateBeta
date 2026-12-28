package com.simibubi.create.foundation.assets;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.Set;
import java.util.stream.Stream;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.Create;

import net.minecraft.SharedConstants;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackMetadataResources;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.VanillaPackResourcesBuilder;
import net.minecraft.server.packs.metadata.MetadataSectionType;
import net.minecraft.server.packs.metadata.pack.PackMetadataSection;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.resources.IoSupplier;
import net.minecraft.server.packs.resources.ResourceMetadata;

public final class AssetFolderPacks {
	private AssetFolderPacks() {
	}

	public static PackResources open(PackLocationInfo location, Path folder, String directory, Component description, String... namespaces) {
		ResourceMetadata metadata = ResourceMetadata.of(
			PackMetadataSection.CLIENT_TYPE,
			new PackMetadataSection(description, SharedConstants.getCurrentVersion().packVersion(PackType.CLIENT_RESOURCES).minorRange())
		);
		PackResources resources = new VanillaPackResourcesBuilder().setMetadata(metadata)
			.exposeNamespace(namespaces)
			.pushAssetPath(PackType.CLIENT_RESOURCES, folder.resolve(directory))
			.build(location)
			.fullResources();
		return new Waiting(resources);
	}

	public static @Nullable Pack pack(PackLocationInfo info, String directory, Component description, PackSelectionConfig selection, String... namespaces) {
		AssetFolder assets = CreateAssets.folder(Create.ID);
		if (assets == null) {
			return null;
		}
		Path folder = assets.path();
		Pack.ResourcesSupplier supplier = new Pack.ResourcesSupplier() {
			@Override
			public PackMetadataResources openMetadata(PackLocationInfo location) {
				return open(location, folder, directory, description, namespaces);
			}

			@Override
			public Stream<PackResources> openResources(PackLocationInfo location, Pack.Metadata metadata) {
				return Stream.of(open(location, folder, directory, description, namespaces));
			}
		};
		return Pack.readMetaAndCreate(info, supplier, PackType.CLIENT_RESOURCES, selection);
	}

	private record Waiting(PackResources delegate) implements PackResources {
		@Override
		public @Nullable IoSupplier<InputStream> getResource(PackType type, Identifier location) {
			CreateAssets.awaitReady();
			return delegate.getResource(type, location);
		}

		@Override
		public void listResources(PackType type, String namespace, String directory, ResourceOutput output) {
			CreateAssets.awaitReady();
			delegate.listResources(type, namespace, directory, output);
		}

		@Override
		public Set<String> getNamespaces(PackType type) {
			return delegate.getNamespaces(type);
		}

		@Override
		public PackLocationInfo location() {
			return delegate.location();
		}

		@Override
		public @Nullable IoSupplier<InputStream> getRootResource(String... path) {
			CreateAssets.awaitReady();
			return delegate.getRootResource(path);
		}

		@Override
		public <T> @Nullable T getMetadataSection(MetadataSectionType<T> type) throws IOException {
			return delegate.getMetadataSection(type);
		}

		@Override
		public void close() {
			delegate.close();
		}
	}
}
