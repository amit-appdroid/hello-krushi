

function clickToOpenAddVideoLibrary() {
    $("#AddLibrayVideos").modal('show');
}

function clickToUploadVideoImages(value, fieldId) {
    if (value === 'uploadImageThumbnail') {
        const ref = firebase.storage().ref();
        const fileInput = document.getElementById("uploadImageThumbnail");
        const file = fileInput.files[0];
        if (file) {
            const contentType = file.type;
            document.getElementById('previewThumbnail').src = 'https://i.gifer.com/origin/34/34338d26023e5515f6cc8969aa027bca.gif';
            if (contentType.startsWith("image/")) {
                const name = file.name;
                const metadata = {
                    contentType: contentType
                };

                const task = ref.child(`${fieldId}/` + name).put(file, metadata);

                task
                    .then(snapshot => snapshot.ref.getDownloadURL())
                    .then((url) => {
                        document.getElementById('previewThumbnail').src = url;
                    })
                    .catch((error) => {
                        swal(error.message);
                    });
            } else {
                swal("Please upload a valid image or video file");
            }
        } else {
            swal("Please upload a ThumbNail file");
        }
    }
}

// function getYoutubeVideoId(url) {
//     const match = url.match(/(?:\?|&)v=([^&#]+)/);
//     return match ? match[1] : null;
// }
function getYoutubeVideoId(url) {
    const regularMatch = url.match(/(?:\?|&)v=([^&#]+)/);
    const shortsMatch = url.match(/(?:\/shorts\/)([^\/?#]+)/);

    if (regularMatch) {
        return regularMatch[1];
    } else if (shortsMatch) {
        return shortsMatch[1];
    } else {
        return null;
    }
}
// const videoId = getYoutubeVideoId(videoUrl);

function UpdateThumbnail(inputField) {
    if (inputField === 'addVideoUrlPath') {
        if($('#addVideoUrlPath').val()){
            document.getElementById('previewThumbnail').classList.remove('d-none');
            document.getElementById('previewThumbnail').src = `https://img.youtube.com/vi/${getYoutubeVideoId($('#addVideoUrlPath').val())}/mqdefault.jpg`;
        }else{
            document.getElementById('previewThumbnail').classList.add('d-none');
        }
    } else {
        if($('#updateVideoUrlPath').val()){
            document.getElementById('previewThumbnailupd').classList.remove('d-none');
            document.getElementById('previewThumbnailupd').src = `https://img.youtube.com/vi/${getYoutubeVideoId($('#updateVideoUrlPath').val())}/mqdefault.jpg`;
        }else{
            document.getElementById('previewThumbnailupd').classList.add('d-none');
        }
    }
};

function ClickTocreateVideoLibrary(btnId) {
    var previewThumbnail = document.getElementById('previewThumbnail');
    var addTitle = document.getElementById('addTitle');
    var addVideoUrlPath = document.getElementById('addVideoUrlPath');
    var addDescription = document.getElementById('addDescription');


    if (
        addTitle.value !== '' &&
        addVideoUrlPath.value !== '' &&
        addDescription.value !== ''
    ) {
        document.getElementById(btnId).innerHTML = '<i class="fas fa-spinner fa-spin" ></i">';

        firebase.firestore().collection('VideoLibrary').add({
            title: addTitle.value,
            link: addVideoUrlPath.value,
            image: '',
            description: addDescription.value,
            date: firebase.firestore.Timestamp.fromDate(new Date())
        }).then(() => {
            swal("Successfully!", "Data Successfully Added...!", "success").then(() => {
                addTitle.value = '';
                addDescription.value = '';
                addVideoUrlPath.value = '';
                $("#AddLibrayVideos").modal('hide');
                window.location.reload();
            })
        })



    } else {
        document.getElementById(btnId).innerHTML = 'Add';
        if (addDescription.value === '') {
            document.getElementById('error-descr-a').classList.add('text-danger');
        } else {
            document.getElementById('error-descr-a').classList.remove('text-danger');
        }
        if (addVideoUrlPath.value === '') {
            document.getElementById('error-link-a').classList.add('text-danger');
        } else {
            document.getElementById('error-link-a').classList.remove('text-danger');
        }
        if (addTitle.value === '') {
            document.getElementById('error-name-a').classList.add('text-danger');
        } else {
            document.getElementById('error-name-a').classList.remove('text-danger');
        }
        if (previewThumbnail.value === ('' || 'https://cdn-icons-png.flaticon.com/512/126/126477.png')) {
            document.getElementById('error-thumbnail-a').classList.add('text-danger');
        } else {
            document.getElementById('error-thumbnail-a').classList.remove('text-danger');
        }
    }


}


document.getElementById('LoadingCircle').classList.remove('d-none');
document.getElementById('renderVideoLibrary').classList.add('d-none');


var pagestatus = 0;
var paginationindex = 0;
var lastVisible;
var tempcollection = [];
var originalcollection = [];
var serNo = 0;
var VideoQuery;

function renderVideoColl() {
    pagestatus = 0;
    paginationindex = 0;
    lastVisible;
    tempcollection = [];
    originalcollection = [];
    serNo = 0;

    VideoQuery = firebase.firestore().collection('VideoLibrary').orderBy('date', 'desc')

    VideoQuery.limit(8).get().then((querySnapshot) => {
        lastVisible = querySnapshot.docs[querySnapshot.size - 1];
        querySnapshot.forEach((doc) => {
            tempcollection.push({
                docId: doc.id,
                serNo: serNo + 1,
                ...doc.data()
            });
        })
    }).then(() => {
        if (tempcollection.length > 0) {
            $("#renderVideoLibrary").empty();
            document.getElementById('LoadingCircle').classList.add('d-none');
            document.getElementById('LoadingCircle').classList.remove('d-flex');
            document.getElementById('renderVideoLibrary').classList.remove('d-none');
            originalcollection[pagestatus] = tempcollection;
            console.log(originalcollection);
            renderVideoCard(originalcollection, pagestatus);
        } else {
            console.log("No data..");
            document.getElementById('LoadingCircle').classList.remove('d-none');
            document.getElementById('renderVideoLibrary').classList.add('d-none');
        }
    })
};

renderVideoColl();


var NextBt = document.getElementById('NextBt');
// var PrevBt = document.getElementById('Previous');

async function nextPage() {
    tempcollection = [];

    if (pagestatus === paginationindex) {
        paginationindex++;
        pagestatus++;
        const querySnapshot = await VideoQuery.startAfter(lastVisible).limit(8).get();
        if (querySnapshot.size === 0) {
            NextBt.disabled = true;
            swal("There is no data available");
            console.log(originalcollection)
        } else {
            // renderProductShopDetails.innerHTML = '';
            lastVisible = querySnapshot.docs[querySnapshot.size - 1];

            querySnapshot.forEach((doc) => {
                tempcollection.push({
                    docId: doc.id,
                    serNo: serNo + 1,
                    ...doc.data()
                });
            })

            originalcollection[pagestatus] = tempcollection;
            renderVideoCard(originalcollection, pagestatus);
            console.log(originalcollection)
        }

    }

}

function renderVideoCard(originalcollection, pagestatus) {
    originalcollection[pagestatus].forEach((data) => {
        $("#renderVideoLibrary").append(`
            <div class="col-12 col-sm-12 col-xl-4 col-md-6 col-lg-4 mb-1" id="remove-${data.docId}">
                <div class="card border-0 shadow-sm rounded-0" style="width:100%; height: 25rem;">
                    <div class="card-header border-0 shadow-none rounded-0 bg-transparent text-end" >
                        <button type="button" class="btn btn-sm btn-info border-0 shadow-sm rounded-0" onclick="clickToEdit('${data.docId}')"><i class="fas fa-pen-alt"></i></button>
                        <button type="button" class="btn btn-sm btn-danger border-0 shadow-sm rounded-0" onclick="clickToDelete('${data.docId}')"><i class="fas fa-trash"></i></button>
                    </div>
                    <div class="card-body">
                        <img style="width:100%; height:150px; object-fit:cover;" src="https://img.youtube.com/vi/${getYoutubeVideoId(data.link)}/mqdefault.jpg" class="card-img mb-3" alt="${data.image}" />
                        <h6 class="line-title-cut" >${data.title}</h6>
                        <div style="font-size: 12px;" >
                            <a href="${data.link}" target="_blank">${data.link}<a>
                        <div>
                        <div class="line-desc-cut" >${data.description}<div>
                    </div>
                </div>
            </div>
        `);
    })
}


function clickToDelete(id) {
    swal({
        title: "Are you sure?",
        text: "Do you want to Delete this data",
        icon: "warning",
        buttons: !0,
        dangerMode: !0
    }).then(n => {
        n && firebase.firestore().collection("VideoLibrary").doc(id).delete().then(function () {

            document.getElementById(`remove-${id}`).remove();
            swal("Successfull", "Document Deleted ", "success")
        }).catch(function (e) {
            console.error("Error removing document: ", e)
        })
    })
}


var updatedDocId = '';
function clickToEdit(id) {
    updatedDocId = id;
    console.log(updatedDocId);
    $("#UpdateLibrayVideos").modal('show');
    var previewThumbnail = document.getElementById('previewThumbnailupd');
    var updateTitle = document.getElementById('updateTitle');
    var updateVideoUrlPath = document.getElementById('updateVideoUrlPath');
    var updateDescription = document.getElementById('updateDescription');

    firebase.firestore().collection('VideoLibrary').doc(updatedDocId).get().then((doc) => {
        if (doc.exists) {
            previewThumbnail.src = `https://img.youtube.com/vi/${getYoutubeVideoId(doc.data().link)}/mqdefault.jpg`;
            updateDescription.value = doc.data().description;
            updateTitle.value = doc.data().title;
            updateVideoUrlPath.value = doc.data().link;
            document.getElementById('previewThumbnailupd').classList.remove('d-none');
        } else {
            console.log('ntg')
        }
    })

}



function ClickToupdateVideoLibrary(btnId) {
    var previewThumbnail = document.getElementById('previewThumbnailupd');
    var updateTitle = document.getElementById('updateTitle');
    var updateVideoUrlPath = document.getElementById('updateVideoUrlPath');
    var updateDescription = document.getElementById('updateDescription');


    if (
        updateTitle.value !== '' &&
        updateVideoUrlPath.value !== '' &&
        updateDescription.value !== ''
    ) {
        document.getElementById(btnId).innerHTML = '<i class="fas fa-spinner fa-spin" ></i">';

        firebase.firestore().collection('VideoLibrary').doc(updatedDocId).update({
            title: updateTitle.value,
            link: updateVideoUrlPath.value,
            image: '',
            description: updateDescription.value,
        }).then(() => {
            $("#UpdateLibrayVideos").modal('hide');
            swal("Successfully!", "Data Successfully Updated....!", "success").then(() => {
                $(`#remove-${updatedDocId}`).html(` 
                    <div class="card border-0 shadow-sm rounded-0" style="width:100%; height: 25rem;">
                        <div class="card-header border-0 shadow-none rounded-0 bg-transparent text-end" >
                            <button type="button" class="btn btn-sm btn-info border-0 shadow-sm rounded-0" onclick="clickToEdit('${updatedDocId}')"><i class="fas fa-pen-alt"></i></button>
                            <button type="button" class="btn btn-sm btn-danger border-0 shadow-sm rounded-0" onclick="clickToDelete('${updatedDocId}')"><i class="fas fa-trash"></i></button>
                        </div>
                        <div class="card-body">
                        <img style="width:100%; height: 150px; object-fit:cover; ${previewThumbnail.src ? '' : 'opacity:.5'}" src="${previewThumbnail.src ? `${previewThumbnail.src}` : `./img/logo_2.png`}" class="card-img mb-3" alt="${previewThumbnail.src}" />
                            <h6 class="line-title-cut" >${updateTitle.value}</h6>
                            <div style="font-size: 12px;" >
                                <a href="${updateVideoUrlPath.value}" target="_blank">${updateVideoUrlPath.value}<a>
                            <div>
                            <div class="line-desc-cut" >${updateDescription.value}<div>
                        </div>
                    </div>
                 `);
                updateTitle.value = '';
                updateDescription.value = '';
                updateVideoUrlPath.value = '';
                previewThumbnail.src = 'https://cdn-icons-png.flaticon.com/512/126/126477.png';
                document.getElementById(btnId).innerHTML = 'Update';
            })
        })



    } else {
        document.getElementById(btnId).innerHTML = 'Update';
        if (addDescription.value === '') {
            document.getElementById('error-descr-a').classList.add('text-danger');
        } else {
            document.getElementById('error-descr-a').classList.remove('text-danger');
        }
        if (addVideoUrlPath.value === '') {
            document.getElementById('error-link-a').classList.add('text-danger');
        } else {
            document.getElementById('error-link-a').classList.remove('text-danger');
        }
        if (addTitle.value === '') {
            document.getElementById('error-name-a').classList.add('text-danger');
        } else {
            document.getElementById('error-name-a').classList.remove('text-danger');
        }
    }


}